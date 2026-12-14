package delivery_service.validation;

import delivery_service.DTO.request.CreateItemRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CreateItemRequestValidator implements ConstraintValidator<ValidCreateItem, CreateItemRequest> {

    @Override
    public boolean isValid(CreateItemRequest r, ConstraintValidatorContext ctx) {
        if (r == null || r.type() == null) return true;

        boolean ok = true;
        switch (r.type()) {
            case FLOWER, MEDICINE -> {
                if (r.count() == null || r.count() < 1) {
                    addError(ctx, "count", "количество должно быть больше 0");
                    ok = false;
                }
            }
            case FOOD -> {
                if (r.calories() == null) {
                    addError(ctx, "calories", "укажите количество калорий");
                    ok = false;
                }
                if (r.weight() == null) {
                    addError(ctx, "weight", "укажите вес");
                    ok = false;
                }
                if (r.vegetarian() == null) {
                    addError(ctx, "vegetarian", "укажите, является ли блюдо вегетарианским");
                    ok = false;
                }
            }
            case PRODUCT -> {
                if (r.calories() == null) {
                    addError(ctx, "calories", "укажите количество калорий");
                    ok = false;
                }
                if (r.weight() == null) {
                    addError(ctx, "weight", "укажите вес");
                    ok = false;
                }
            }
        }
        if (!ok) ctx.disableDefaultConstraintViolation();
        return ok;
    }

    private void addError(ConstraintValidatorContext ctx, String field, String message) {
        ctx.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
