package delivery_service.repository;

import delivery_service.DTO.request.DeleteItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.BaseItem;
import delivery_service.entity.OrderPart;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.AccessDeniedException;
import delivery_service.exception.ItemNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public interface ServicesInterface<T extends BaseItem> {

    List<T> getAll();

    ITEM_TYPE getType();

    Optional<T> findBySku(String sku);

    JpaRepository<T, Long> getRepository();

    @Transactional
    void edit(@Valid EditItemRequest request, Long establishmentId);
    default T editBase(T baseItem, EditItemRequest request, Long establishmentId) {
        if (request.price() != null) baseItem.setPrice(request.price());
        if (request.name() != null) baseItem.setName(request.name());
        if (request.description() != null) baseItem.setDescription(request.description());
        return baseItem;
    }

    @Transactional
    default void delete(@Valid DeleteItemRequest request) {
        T item = findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        item.setActive(false);
        getRepository().save(item);
    }

    default List<? extends BaseItem> getAllActive() {
        return getAll().stream()
                .filter(BaseItem::isActive)
                .toList();
    }
}
