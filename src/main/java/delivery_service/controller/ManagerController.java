package delivery_service.controller;

import delivery_service.ApiResponse;
import delivery_service.DTO.request.DeleteItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.BaseItem;
import delivery_service.entity.User;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.IllegalSkuTypeException;
import delivery_service.repository.ServicesInterface;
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
}
