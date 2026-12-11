package cl.ipss.practicas.model;

/**
 * Estados por los que pasa una práctica profesional.
 *
 * Se modela como enumerado y no como texto libre para que el valor sea siempre
 * uno de los permitidos. Cada constante lleva una etiqueta legible, que es lo
 * que muestran las vistas, y un color de Bootstrap para el distintivo.
 */
public enum EstadoPractica {

    PENDIENTE("Pendiente de inicio", "secondary"),
    EN_CURSO("En curso", "primary"),
    FINALIZADA("Finalizada", "info"),
    APROBADA("Aprobada", "success"),
    RECHAZADA("Rechazada", "danger");

    private final String etiqueta;
    private final String color;

    EstadoPractica(String etiqueta, String color) {
        this.etiqueta = etiqueta;
        this.color = color;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getColor() {
        return color;
    }

    /**
     * Indica si el estado corresponde a una práctica ya evaluada por el
     * profesor. Una práctica evaluada no debería modificarse por el estudiante.
     */
    public boolean esFinal() {
        return this == APROBADA || this == RECHAZADA;
    }
}
