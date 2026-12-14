package delivery_service.service;

import delivery_service.DTO.request.CreateItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Establishment;
import delivery_service.entity.Product;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.BaseItemRepository;
import delivery_service.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService implements ServicesInterface<Product> {

    private final ProductRepository productRepository;
    private final AccessControlService accessControlService;

    @Override
    public BaseItemRepository<Product> getRepository() {
        return productRepository;
    }

    @Override
    public List<Product> getAll() {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            throw new NoItemsException();
        }
        return products;
    }

    @Override
    public ITEM_TYPE getType() {
        return ITEM_TYPE.PRODUCT;
    }

    @Override
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Product product = findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        product = editBase(product, request, establishmentId);
        if (request.weight() != null) product.setWeight(request.weight());
        if (request.calories() != null) product.setCalories(request.calories());
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void create(@Valid CreateItemRequest request, Establishment establishment) {
        Product product = new Product();
        accessControlService.check(product.getEstablishment().getId(), establishment.getId());
        createBase(request, product, establishment);
        product.setCalories(request.calories());
        product.setWeight(request.weight());
        productRepository.save(product);
    }

    @Override
    public void check(Long itemEstId, Long estId) {
        accessControlService.check(itemEstId, estId);
    }
}
