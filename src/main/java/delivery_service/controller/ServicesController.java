package delivery_service.controller;

import delivery_service.ApiResponse;
import delivery_service.DTO.request.AddToCartRequest;
import delivery_service.entity.BaseItem;
import delivery_service.entity.User;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.IllegalSkuTypeException;
import delivery_service.repository.ServicesInterface;
import delivery_service.service.OrderService;
import delivery_service.service.SkuTypeService;
import delivery_service.service.TokenService;
import delivery_service.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tools.jackson.core.ObjectReadContext;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServicesController {

    private final List<ServicesInterface<? extends BaseItem>> services;
    private final TokenService tokenService;
    private final UserService userService;
    private final OrderService orderService;

    @GetMapping("/data/{type}")
    public ApiResponse<List<?>> getData(@PathVariable String type,
                                        HttpServletRequest request) {
        ITEM_TYPE itemType = ITEM_TYPE.getType(type);
        ServicesInterface<? extends BaseItem> servicesInterface = services.stream()
                .filter(s -> s.getType().equals(itemType))
                .findFirst()
                .orElseThrow(IllegalSkuTypeException::new);
        List<? extends BaseItem> items = servicesInterface.getAllActive();
        User user = userService.findByLogin(tokenService.extractLogin(tokenService.extractTokenFromCookies(request)));
        List<String> skus = orderService.getCartSkus(user);
        return ApiResponse.success(Map.of("items", items,
                                          "bucket", skus));
    }

    @PostMapping("/add")
    public ApiResponse<Void> addToCart(@Valid @RequestBody AddToCartRequest addToCartRequest,
                                       @AuthenticationPrincipal User user) {
        String sku = addToCartRequest.sku();
        ITEM_TYPE type = SkuTypeService.getTypeOfSku(sku);
        orderService.addToCart(user, sku, type, addToCartRequest.count());
        return ApiResponse.success();
    }
}
