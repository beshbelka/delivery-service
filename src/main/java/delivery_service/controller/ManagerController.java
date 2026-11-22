package delivery_service.controller;

import delivery_service.ApiResponse;
import delivery_service.entity.BaseItem;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.ServicesInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
                .orElseThrow(NoItemsException::new);
        return ApiResponse.success(Map.of("data",servicesInterface.getAll()));
    }

    @GetMapping("/food")
    public ApiResponse<Void> getFood() {
        return ApiResponse.success();
    }


}
