package cl.ipss.practicas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Registro de la bitácora de auditoría.
 *
 * A diferencia del resto del modelo, esta clase NO se guarda en la base
 * relacional sino en MONGODB, la base no relacional del proyecto.
 *
 * La razón es práctica: cada cambio necesita guardar los valores del registro
 * afectado, y esos valores son distintos según la entidad que se modificó. En
 * una tabla relacional habría que crear una columna por cada campo posible, o
 * guardar todo como texto. MongoDB almacena documentos, de modo que el mapa
 * "datos" puede tener una forma distinta en cada registro sin cambiar el
 * esquema.
 *
 * @Document indica la colección de MongoDB donde se guarda, el equivalente a
 * una tabla en el mundo relacional.
 */
@Document(collection = "bitacora_auditoria")
public class RegistroAuditoria {

    /** Identificador del documento. MongoDB lo genera automáticamente. */
    @Id
    private String id;

    /** Nombre de la entidad afectada, por ejemplo "Práctica". */
    @Indexed
    private String entidad;

    /** Identificador del registro afectado en la base relacional. */
    private Long idEntidad;

    /** Acción realizada: CREAR, ACTUALIZAR o ELIMINAR. */
    @Indexed
    private String accion;

    /** Correo del usuario que ejecutó la acción. */
    @Indexed
    private String usuario;

    /** Rol con el que actuó: ESTUDIANTE o PROFESOR. */
    private String rol;

    /** Momento exacto del cambio. */
    private LocalDateTime fechaHora;

    /** Resumen legible, por ejemplo "Práctica de Juan Soto en Constructora Andes". */
    private String detalle;

    /**
     * Valores del registro al momento del cambio.
     * Es un mapa libre: cada entidad guarda los campos que le interesan.
     * Esta flexibilidad es la que justifica usar una base documental.
     */
    private Map<String, Object> datos;

    public RegistroAuditoria() {
    }

    public RegistroAuditoria(String entidad, Long idEntidad, String accion, String usuario,
                             String rol, String detalle, Map<String, Object> datos) {
        this.entidad = entidad;
        this.idEntidad = idEntidad;
        this.accion = accion;
        this.usuario = usuario;
        this.rol = rol;
        this.detalle = detalle;
        this.datos = datos;
        this.fechaHora = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    public Long getIdEntidad() {
        return idEntidad;
    }

    public void setIdEntidad(Long idEntidad) {
        this.idEntidad = idEntidad;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public Map<String, Object> getDatos() {
        return datos;
    }

    public void setDatos(Map<String, Object> datos) {
        this.datos = datos;
    }
}
