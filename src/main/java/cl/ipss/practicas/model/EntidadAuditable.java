package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Clase base con los datos de auditoría que comparten todas las entidades.
 *
 * Esta es la PRIMERA forma de herencia que usa el proyecto: @MappedSuperclass.
 * A diferencia de @Entity, esta clase NO genera una tabla propia. Sus columnas
 * se copian dentro de la tabla de cada clase que la hereda, lo que evita repetir
 * los cuatro campos de auditoría en cada entidad.
 *
 * @EntityListeners(AuditingEntityListener.class) conecta la entidad con el
 * mecanismo de auditoría de Spring Data: antes de cada inserción o actualización,
 * Spring rellena automáticamente la fecha y el usuario responsable del cambio.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class EntidadAuditable {

    /** Usuario que creó el registro. Lo entrega la clase AuditorAwareImpl. */
    @CreatedBy
    @Column(name = "creado_por", updatable = false, length = 120)
    private String creadoPor;

    /** Momento de la creación. updatable = false impide que cambie después. */
    @CreatedDate
    @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;

    /** Usuario que realizó la última modificación. */
    @LastModifiedBy
    @Column(name = "modificado_por", length = 120)
    private String modificadoPor;

    /** Momento de la última modificación. */
    @LastModifiedDate
    @Column(name = "modificado_en")
    private LocalDateTime modificadoEn;

    public String getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(String creadoPor) {
        this.creadoPor = creadoPor;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public String getModificadoPor() {
        return modificadoPor;
    }

    public void setModificadoPor(String modificadoPor) {
        this.modificadoPor = modificadoPor;
    }

    public LocalDateTime getModificadoEn() {
        return modificadoEn;
    }

    public void setModificadoEn(LocalDateTime modificadoEn) {
        this.modificadoEn = modificadoEn;
    }
}
