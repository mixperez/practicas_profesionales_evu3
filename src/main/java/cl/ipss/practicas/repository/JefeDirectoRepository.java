package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.JefeDirecto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Repositorio de los supervisores de cada empresa. */
public interface JefeDirectoRepository extends JpaRepository<JefeDirecto, Long> {

    /** Jefes de una empresa concreta, para filtrar el desplegable del formulario. */
    List<JefeDirecto> findByEmpresaIdOrderByNombreAsc(Long empresaId);

    List<JefeDirecto> findAllByOrderByNombreAsc();
}
