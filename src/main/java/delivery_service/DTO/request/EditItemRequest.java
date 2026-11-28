package delivery_service.DTO.request;

import delivery_service.enums.ITEM_TYPE;
import jakarta.validation.constraints.*;

public record EditItemRequest(
        @NotBlank(message = "Неверный артикул") String sku,
        @NotNull(message = "Неверный тип товара") ITEM_TYPE type,
        @DecimalMin(value = "1.0", message = "Цена должна быть не меньше 1") Double price,
        String name,
        String description,
        @PositiveOrZero(message = "Количество должно быть неотрицательным") Integer count,
        @Min(value = 1, message = "Вес должен быть не менее 1") Integer weight,
        @PositiveOrZero(message = "Количество калорий должно быть неотрицательное") Integer calories,
        Boolean vegetarian
) {
}
