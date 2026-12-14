package delivery_service.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CreateItemRequestValidator.class)
public @interface ValidCreateItem {
    String message() default "Некорректные поля для указанного типа товаров";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
