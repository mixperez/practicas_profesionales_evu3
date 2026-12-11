package cl.ipss.practicas.validacion;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementación de la validación @RutValido.
 *
 * Comprueba el dígito verificador del RUT chileno con el algoritmo de módulo 11:
 * se multiplica cada dígito del número, de derecha a izquierda, por la serie
 * 2, 3, 4, 5, 6, 7 que se repite; se suman los productos; y el dígito esperado
 * se obtiene de restar a 11 el resto de dividir esa suma por 11.
 */
public class RutValidador implements ConstraintValidator<RutValido, String> {

    @Override
    public boolean isValid(String rut, ConstraintValidatorContext contexto) {
        // Un valor vacío no se considera inválido aquí: de exigir el campo se
        // encarga @NotBlank. Cada anotación valida una sola cosa.
        if (rut == null || rut.isBlank()) {
            return true;
        }

        // Se eliminan puntos, guion y espacios para trabajar solo con el número
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();

        if (limpio.length() < 2) {
            return false;
        }

        String numero = limpio.substring(0, limpio.length() - 1);
        char digitoIngresado = limpio.charAt(limpio.length() - 1);

        // El cuerpo del RUT debe ser numérico
        if (!numero.matches("\\d+")) {
            return false;
        }

        return digitoIngresado == calcularDigitoVerificador(numero);
    }

    /** Calcula el dígito verificador que corresponde al número recibido. */
    private char calcularDigitoVerificador(String numero) {
        int suma = 0;
        int multiplicador = 2;

        // Se recorre el número de derecha a izquierda
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);

        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }
}
