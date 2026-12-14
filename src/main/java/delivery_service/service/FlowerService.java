package delivery_service.service;

import delivery_service.DTO.request.CreateItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Establishment;
import delivery_service.entity.Flower;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.BaseItemRepository;
import delivery_service.repository.FlowerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FlowerService implements ServicesInterface<Flower> {

    private final FlowerRepository flowerRepository;
    private final AccessControlService accessControlService;

    @Override
    public BaseItemRepository<Flower> getRepository() {
        return flowerRepository;
    }

    @Override
    public List<Flower> getAll() {
        List<Flower> flowers = flowerRepository.findAll();
        if (flowers.isEmpty()) {
            throw new NoItemsException();
        }
        return flowers;
    }

    @Override
    public ITEM_TYPE getType() {
        return ITEM_TYPE.FLOWER;
    }

    @Override
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Flower flower = flowerRepository.findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        flower = editBase(flower, request, establishmentId);
        if (request.count() != null) flower.setCount(request.count());
        flowerRepository.save(flower);
    }

    @Transactional
    public void create(CreateItemRequest request, Establishment establishment) {
        Flower flower = new Flower();
        accessControlService.check(flower.getEstablishment().getId(), establishment.getId());
        createBase(request, flower, establishment);
        flower.setCount(request.count());
        flowerRepository.save(flower);
    }

    @Override
    public void check(Long itemEstId, Long estId) {
        accessControlService.check(itemEstId, estId);
    }
}
