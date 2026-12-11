package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Practica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de prácticas. Concentra las consultas de la entidad central.
 *
 * Combina las dos formas que ofrece Spring Data JPA: consultas derivadas del
 * nombre del método, para los casos simples, y consultas JPQL con @Query cuando
 * se necesita traer datos relacionados o filtrar por varios criterios.
 */
public interface PracticaRepository extends JpaRepository<Practica, Long> {

    /**
     * Todas las prácticas con sus relaciones ya cargadas.
     *
     * JOIN FETCH trae en una sola consulta la práctica, el estudiante, la
     * empresa, el jefe y el profesor. Sin esto, Hibernate lanzaría una consulta
     * adicional por cada fila al mostrar el listado, problema conocido como
     * N+1 consultas.
     */
    @Query("""
           SELECT p FROM Practica p
           JOIN FETCH p.estudiante e
           JOIN FETCH p.empresa em
           JOIN FETCH p.jefeDirecto j
           JOIN FETCH p.profesorSupervisor pr
           ORDER BY p.fechaInicio DESC
           """)
    List<Practica> buscarTodasConDetalle();

    /** Prácticas de un estudiante concreto, para su propia pantalla. */
    @Query("""
           SELECT p FROM Practica p
           JOIN FETCH p.estudiante e
           JOIN FETCH p.empresa em
           JOIN FETCH p.jefeDirecto j
           JOIN FETCH p.profesorSupervisor pr
           WHERE e.id = :estudianteId
           ORDER BY p.fechaInicio DESC
           """)
    List<Practica> buscarPorEstudiante(@Param("estudianteId") Long estudianteId);

    /** Una práctica con todo su detalle, para la vista de ficha. */
    @Query("""
           SELECT p FROM Practica p
           JOIN FETCH p.estudiante e
           JOIN FETCH p.empresa em
           JOIN FETCH p.jefeDirecto j
           JOIN FETCH p.profesorSupervisor pr
           WHERE p.id = :id
           """)
    Optional<Practica> buscarConDetalle(@Param("id") Long id);

    /**
     * Búsqueda del profesor por texto libre sobre el nombre del estudiante o
     * de la empresa. Si el texto viene vacío, el LIKE con dos comodines deja
     * pasar todas las filas, de modo que el mismo método sirve para listar todo.
     */
    @Query("""
           SELECT p FROM Practica p
           JOIN FETCH p.estudiante e
           JOIN FETCH p.empresa em
           JOIN FETCH p.jefeDirecto j
           JOIN FETCH p.profesorSupervisor pr
           WHERE LOWER(e.nombres) LIKE LOWER(CONCAT('%', :texto, '%'))
              OR LOWER(e.apellidos) LIKE LOWER(CONCAT('%', :texto, '%'))
              OR LOWER(em.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
           ORDER BY p.fechaInicio DESC
           """)
    List<Practica> filtrarPorTexto(@Param("texto") String texto);

    /** Igual que el anterior, pero además restringido a un estado. */
    @Query("""
           SELECT p FROM Practica p
           JOIN FETCH p.estudiante e
           JOIN FETCH p.empresa em
           JOIN FETCH p.jefeDirecto j
           JOIN FETCH p.profesorSupervisor pr
           WHERE p.estado = :estado
             AND (LOWER(e.nombres) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(e.apellidos) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(em.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
           ORDER BY p.fechaInicio DESC
           """)
    List<Practica> filtrarPorEstadoYTexto(@Param("estado") EstadoPractica estado,
                                          @Param("texto") String texto);

    /**
     * Comprueba si el estudiante ya tiene otra práctica que se cruce con las
     * fechas indicadas. Dos periodos se solapan cuando cada uno empieza antes
     * de que termine el otro.
     *
     * El parámetro idExcluido permite ignorar la propia práctica al editarla;
     * cuando se está creando una nueva se envía -1, un id que no existe.
     */
    @Query("""
           SELECT COUNT(p) > 0 FROM Practica p
           WHERE p.estudiante.id = :estudianteId
             AND p.id <> :idExcluido
             AND p.fechaInicio <= :fechaTermino
             AND p.fechaTermino >= :fechaInicio
           """)
    boolean existeSolapamiento(@Param("estudianteId") Long estudianteId,
                               @Param("fechaInicio") LocalDate fechaInicio,
                               @Param("fechaTermino") LocalDate fechaTermino,
                               @Param("idExcluido") Long idExcluido);

    long countByEstado(EstadoPractica estado);
}
