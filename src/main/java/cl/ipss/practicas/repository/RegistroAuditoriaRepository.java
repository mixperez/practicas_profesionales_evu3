package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.RegistroAuditoria;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * Repositorio de la bitácora de auditoría, en MONGODB.
 *
 * Extiende MongoRepository en lugar de JpaRepository. La forma de trabajar es
 * la misma (Spring Data genera la implementación a partir del nombre de los
 * métodos), pero por debajo consulta una colección de documentos y no una tabla.
 * Esto muestra que el mismo estilo de programación sirve para una base
 * relacional y para una no relacional.
 */
public interface RegistroAuditoriaRepository extends MongoRepository<RegistroAuditoria, String> {

    /** Últimos movimientos registrados, del más reciente al más antiguo. */
    List<RegistroAuditoria> findTop100ByOrderByFechaHoraDesc();

    /** Historial completo de un registro concreto, para seguir su trazabilidad. */
    List<RegistroAuditoria> findByEntidadAndIdEntidadOrderByFechaHoraDesc(String entidad, Long idEntidad);

    /** Movimientos de un usuario, para revisar quién hizo qué. */
    List<RegistroAuditoria> findByUsuarioOrderByFechaHoraDesc(String usuario);
}
