package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Repositorio de profesores. Equivalente al de estudiantes, sobre la otra subclase. */
public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    Optional<Profesor> findByEmailIgnoreCase(String email);

    List<Profesor> findByActivoTrueOrderByApellidosAscNombresAsc();
}
