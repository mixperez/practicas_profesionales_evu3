package cl.ipss.practicas.repository;

import cl.ipss.practicas.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/** Repositorio de empresas. */
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    List<Empresa> findAllByOrderByNombreAsc();

    /*
     * Trae las empresas junto con sus jefes directos en una sola consulta.
     * Se usa en el listado porque la pantalla muestra la cantidad de jefes de
     * cada empresa: sin el JOIN FETCH la colección queda sin cargar y la vista
     * falla, ya que la sesión de Hibernate se cierra al salir del servicio.
     */
    @Query("""
           SELECT DISTINCT e FROM Empresa e
           LEFT JOIN FETCH e.jefes
           ORDER BY e.nombre ASC
           """)
    List<Empresa> buscarTodasConJefes();

    Optional<Empresa> findByRut(String rut);
}
