package delivery_service.DTO.request;

import delivery_service.enums.ITEM_TYPE;
import delivery_service.validation.ValidCreateItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@ValidCreateItem
public record CreateItemRequest(
        @NotNull ITEM_TYPE type,
        Long establishmentId,
        @NotNull @Min(1) Double price,
        @NotNull @Min(0) Long stockQuantity,
        @NotBlank String name,
        @NotBlank String description,
        Integer count,
        Boolean vegetarian,
        Integer calories,
        Integer weight
) {
}
