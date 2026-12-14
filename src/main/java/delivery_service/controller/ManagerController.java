package delivery_service.controller;

import delivery_service.ApiResponse;
import delivery_service.DTO.request.CreateItemRequest;
import delivery_service.DTO.request.DeleteItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.DTO.request.RestoreItemRequest;
import delivery_service.entity.BaseItem;
import delivery_service.entity.User;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.EstablishmentIdIsIncorrectException;
import delivery_service.exception.IllegalSkuTypeException;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.service.EstablishmentService;
import delivery_service.service.ServicesInterface;
import delivery_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final List<ServicesInterface<? extends BaseItem>> servicesInterfaces;
    private final OrderService orderService;
    private final EstablishmentService establishmentService;


    @GetMapping("/data")
    public ApiResponse<List<? extends BaseItem>> getData(String type) {
        ITEM_TYPE itemType = ITEM_TYPE.getType(type);
        ServicesInterface<? extends BaseItem> servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equals(itemType))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        return ApiResponse.success(Map.of("data",servicesInterface.getAll()));
    }

    @PatchMapping("/edit")
    public ApiResponse<Void> editItem(@Valid @RequestBody EditItemRequest request,
                                      @AuthenticationPrincipal User user) {
        Long establishmentId = user.getEstablishment() != null ? user.getEstablishment().getId() : null;
        ServicesInterface<? extends BaseItem> servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equals(request.type()))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        servicesInterface.edit(request, establishmentId);
        return ApiResponse.success();
    }

    @DeleteMapping("/delete")
    public ApiResponse<Void> deleteItem(@Valid @RequestBody DeleteItemRequest request,
                                        @AuthenticationPrincipal User user) {
        Long establishmentId = user.getEstablishment() != null ? user.getEstablishment().getId() : null;
        ServicesInterface<? extends BaseItem> servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equals(request.type()))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        orderService.delete(request, establishmentId);
        servicesInterface.delete(request);
        return ApiResponse.success();
    }

    @PostMapping("/create")
    public ApiResponse<Void> createItem(@Valid @RequestBody CreateItemRequest request,
                                        @AuthenticationPrincipal User user) {
        if (user.getEstablishment() == null && request.establishmentId() == null) {
            throw new EstablishmentIdIsIncorrectException();
        }
        if (user.getEstablishment() != null) {
            if (!user.getEstablishment().getId().equals(request.establishmentId())) {
                throw new EstablishmentIdIsIncorrectException();
            }
        }
        ServicesInterface<? extends BaseItem> servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equals(request.type()))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        servicesInterface.create(request, user.getEstablishment() == null ? establishmentService.findById(request.establishmentId()) : user.getEstablishment());
        return ApiResponse.success();
    }

    @PatchMapping("/restore")
    public ApiResponse<Void> restoreItem(@Valid @RequestBody RestoreItemRequest request,
                                         @AuthenticationPrincipal User user) {
        ServicesInterface<? extends BaseItem> servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equals(request.type()))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        servicesInterface.restore(request.sku(), user.getEstablishment() == null ? null : user.getEstablishment().getId());
        return ApiResponse.success();
    }
}
