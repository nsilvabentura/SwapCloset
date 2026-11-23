package es.safareyes.swapcloset.validacion;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = EdadMinimaValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface EdadMinima {
    String message() default "Debes tener al menos 16 años para registrarte en SwapCloset";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    int value() default 16;
}