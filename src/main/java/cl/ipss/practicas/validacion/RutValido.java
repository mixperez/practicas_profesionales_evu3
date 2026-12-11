package cl.ipss.practicas.validacion;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validación personalizada para el RUT chileno.
 *
 * Las anotaciones que trae Bean Validation (@NotBlank, @Email, @Size) solo
 * comprueban formatos genéricos. Aquí se define una anotación propia que además
 * verifica el dígito verificador, de modo que un RUT mal tipeado se rechace
 * antes de llegar a la base de datos.
 *
 * Se usa igual que las anotaciones estándar: basta escribir @RutValido sobre el
 * campo y Spring la ejecuta durante la validación con @Valid.
 */
@Documented
@Constraint(validatedBy = RutValidador.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface RutValido {

    String message() default "El RUT ingresado no es válido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
