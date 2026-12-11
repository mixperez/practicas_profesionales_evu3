package cl.ipss.practicas.service;

/**
 * Excepción que se lanza cuando se incumple una regla de negocio, por ejemplo
 * al intentar registrar una práctica cuyas fechas se cruzan con otra.
 *
 * Extiende RuntimeException para no obligar a declararla en cada método. El
 * controlador la captura y transforma su mensaje en una alerta en pantalla.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
