package delivery_service.repository;

import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.BaseItem;
import delivery_service.exception.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public interface ServicesInterface {

    List<? extends BaseItem> getAll();

    String getType();

    Optional<? extends BaseItem> findBySku(String sku);

    @Transactional
    void edit(EditItemRequest request, Long establishmentId);
    @Transactional
    default <T extends BaseItem> T editBase(T baseItem, EditItemRequest request, Long establishmentId) {
        if (establishmentId != null && !Objects.equals(baseItem.getEstablishment().getId(), establishmentId)) throw new AccessDeniedException();
        if (request.price() != null) baseItem.setPrice(request.price());
        if (request.name() != null) baseItem.setName(request.name());
        if (request.description() != null) baseItem.setDescription(request.description());
        return baseItem;
    }
}
