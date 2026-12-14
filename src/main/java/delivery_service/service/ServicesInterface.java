package delivery_service.service;

import delivery_service.DTO.request.CreateItemRequest;
import delivery_service.DTO.request.DeleteItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.BaseItem;
import delivery_service.entity.Establishment;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.repository.BaseItemRepository;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ServicesInterface<T extends BaseItem> {

    List<T> getAll();

    ITEM_TYPE getType();

    default Optional<T> findBySku(String sku) {
        return getRepository().findBySku(sku);
    }

    BaseItemRepository<T> getRepository();

    @Transactional
    void edit(@Valid EditItemRequest request, Long establishmentId);
    default T editBase(T baseItem, EditItemRequest request, Long estId) {
        check(baseItem.getEstablishment().getId(), estId);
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
    @Transactional
    void create(@Valid CreateItemRequest request, Establishment establishment);
    default void createBase(CreateItemRequest request, T item, Establishment establishment) {
        check(item.getEstablishment().getId(), establishment.getId());
        item.setPrice(request.price());
        item.setStockQuantity(request.stockQuantity());
        item.setName(request.name());
        item.setDescription(request.description());
        item.setEstablishment(establishment);
        item.setSku(generateSku());
        item.setActive(true);
    }

    default String generateSku() {
        return getRepository().generateSku(getSkuPrefix(), getSeqName());
    }
    default String getSeqName() {
        return "seq_" + getType().name().toLowerCase() + "_sku";
    }
    default String getSkuPrefix() {
        ITEM_TYPE type = getType();
        return switch (type) {
            case FLOWER -> "FLWR";
            case FOOD -> "FOOD";
            case MEDICINE -> "MED";
            case PRODUCT -> "PROD";
            default -> "";
        };
    }

    default void restore(String sku, Long estId) {
        T item = getRepository().findBySku(sku).orElseThrow(ItemNotFoundException::new);
        check(item.getEstablishment().getId(), estId);
        if (!item.isActive()) {
            item.setActive(true);
            getRepository().save(item);
        }
    }

    void check(Long itemEstId, Long estId);
}
