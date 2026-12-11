package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de la clase base Persona.
 *
 * Al consultar sobre la clase padre de una jerarquía con herencia, Spring Data
 * devuelve indistintamente estudiantes y profesores, ya instanciados en su tipo
 * concreto. Esto es lo que permite que el proceso de inicio de sesión sea uno
 * solo para ambos perfiles: se busca la persona por su correo y ella misma sabe
 * qué rol tiene.
 */
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    /** Busca a una persona por su correo, que actúa como nombre de usuario. */
    Optional<Persona> findByEmailIgnoreCase(String email);

    boolean existsByRut(String rut);

    boolean existsByEmailIgnoreCase(String email);
}
