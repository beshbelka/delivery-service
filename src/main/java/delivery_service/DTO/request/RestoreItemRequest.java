package delivery_service.DTO.request;

import delivery_service.enums.ITEM_TYPE;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RestoreItemRequest(
        @NotBlank String sku,
        @NotNull ITEM_TYPE type
) {
}
