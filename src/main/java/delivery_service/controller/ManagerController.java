package delivery_service.controller;

import delivery_service.ApiResponse;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.BaseItem;
import delivery_service.entity.User;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.IllegalSkuTypeException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.ServicesInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final List<ServicesInterface> servicesInterfaces;

    @GetMapping("/data")
    public ApiResponse<List<? extends BaseItem>> getData(String type) {
        ServicesInterface servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equalsIgnoreCase(type))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        return ApiResponse.success(Map.of("data",servicesInterface.getAll()));
    }

    @PatchMapping("/edit")
    public ApiResponse<Void> editData(@Valid @RequestBody EditItemRequest request,
                                      @AuthenticationPrincipal User user) {
        Long establishmentId = user.getEstablishment() != null ? user.getEstablishment().getId() : null;
        ServicesInterface servicesInterface = servicesInterfaces.stream()
                .filter(services -> services.getType().equalsIgnoreCase(request.type().name().toLowerCase()))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        servicesInterface.edit(request, establishmentId);
        return ApiResponse.success();
    }
}
