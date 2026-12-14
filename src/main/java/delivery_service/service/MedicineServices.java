package delivery_service.service;

import delivery_service.DTO.request.CreateItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Establishment;
import delivery_service.entity.Medicine;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.BaseItemRepository;
import delivery_service.repository.MedicineRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicineServices implements ServicesInterface<Medicine> {

    private final MedicineRepository medicineRepository;
    private final AccessControlService accessControlService;

    @Override
    public BaseItemRepository<Medicine> getRepository() {
        return medicineRepository;
    }

    @Override
    public List<Medicine> getAll() {
        List<Medicine> medicines = medicineRepository.findAll();
        if (medicines.isEmpty()) {
            throw new NoItemsException();
        }
        return medicines;
    }

    @Override
    public ITEM_TYPE getType() {
        return ITEM_TYPE.MEDICINE;
    }

    @Override
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Medicine medicine = medicineRepository.findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        medicine = editBase(medicine, request, establishmentId);
        if (request.count() != null) medicine.setCount(request.count());
        medicineRepository.save(medicine);
    }

    @Override
    @Transactional
    public void create(@Valid CreateItemRequest request, Establishment establishment) {
        Medicine medicine = new Medicine();
        accessControlService.check(medicine.getEstablishment().getId(), establishment.getId());
        createBase(request, medicine, establishment);
        medicine.setCount(request.count());
        medicineRepository.save(medicine);
    }

    @Override
    public void check(Long itemEstId, Long estId) {
        accessControlService.check(itemEstId, estId);
    }
}
