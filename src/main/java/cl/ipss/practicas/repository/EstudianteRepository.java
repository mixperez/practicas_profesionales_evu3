package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de estudiantes.
 *
 * Aunque Estudiante hereda de Persona, tiene su propio repositorio: las
 * consultas hechas aquí se limitan a la subclase, por lo que nunca devuelven
 * profesores. Hibernate agrega solo el JOIN necesario con la tabla "personas".
 */
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByEmailIgnoreCase(String email);

    Optional<Estudiante> findByRut(String rut);

    /** Estudiantes habilitados, ordenados por apellido, para los desplegables. */
    List<Estudiante> findByActivoTrueOrderByApellidosAscNombresAsc();
}
