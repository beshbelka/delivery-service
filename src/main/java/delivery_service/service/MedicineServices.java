package delivery_service.service;

import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Medicine;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.MedicineRepository;
import delivery_service.repository.ServicesInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicineServices implements ServicesInterface {

    private final MedicineRepository medicineRepository;

    @Override
    public List<Medicine> getAll() {
        List<Medicine> medicines = medicineRepository.findAll();
        if (medicines.isEmpty()) {
            throw new NoItemsException();
        }
        return medicines;
    }

    @Override
    public String getType() {
        return "medicine";
    }

    @Override
    public Optional<Medicine> findBySku(String sku) {
        return medicineRepository.findBySku(sku);
    }

    @Override
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Medicine medicine = medicineRepository.findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        medicine = editBase(medicine, request, establishmentId);
        if (request.count() != null) medicine.setCount(request.count());
        medicineRepository.save(medicine);
    }

}
