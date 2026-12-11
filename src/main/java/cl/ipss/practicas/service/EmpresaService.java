package cl.ipss.practicas.service;

import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de negocio de las empresas y sus supervisores.
 *
 * Completa el CRUD del perfil del profesor: además de administrar prácticas,
 * mantiene el catálogo de empresas donde los estudiantes las realizan.
 */
@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeRepository;
    private final AuditoriaService auditoria;

    public EmpresaService(EmpresaRepository empresaRepository,
                          JefeDirectoRepository jefeRepository,
                          AuditoriaService auditoria) {
        this.empresaRepository = empresaRepository;
        this.jefeRepository = jefeRepository;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<Empresa> listar() {
        return empresaRepository.buscarTodasConJefes();
    }

    @Transactional(readOnly = true)
    public Empresa obtener(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("La empresa indicada no existe."));
    }

    @Transactional(readOnly = true)
    public List<JefeDirecto> jefesDe(Long empresaId) {
        return jefeRepository.findByEmpresaIdOrderByNombreAsc(empresaId);
    }

    /**
     * Crea o actualiza una empresa.
     *
     * La comprobación del RUT repetido se hace aquí, además de la restricción
     * unique de la base de datos, para mostrar un mensaje entendible en lugar
     * de un error técnico de SQL.
     */
    @Transactional
    public Empresa guardar(Empresa empresa) {
        empresaRepository.findByRut(empresa.getRut()).ifPresent(existente -> {
            boolean esOtra = empresa.getId() == null || !existente.getId().equals(empresa.getId());
            if (esOtra) {
                throw new ReglaNegocioException(
                        "Ya existe una empresa registrada con el RUT " + empresa.getRut() + ".");
            }
        });

        boolean esNueva = empresa.getId() == null;
        Empresa guardada = empresaRepository.save(empresa);

        auditoria.registrar("Empresa", guardada.getId(),
                esNueva ? AuditoriaService.CREAR : AuditoriaService.ACTUALIZAR,
                "Empresa " + guardada.getNombre(), datosDe(guardada));

        return guardada;
    }

    /** Agrega un supervisor a una empresa existente. */
    @Transactional
    public JefeDirecto agregarJefe(Long empresaId, JefeDirecto jefe) {
        Empresa empresa = obtener(empresaId);
        jefe.setEmpresa(empresa);

        JefeDirecto guardado = jefeRepository.save(jefe);

        auditoria.registrar("JefeDirecto", guardado.getId(), AuditoriaService.CREAR,
                "Jefe directo " + guardado.getNombre() + " en " + empresa.getNombre(),
                Map.of("nombre", guardado.getNombre(),
                       "cargo", guardado.getCargo(),
                       "empresa", empresa.getNombre()));

        return guardado;
    }

    private Map<String, Object> datosDe(Empresa empresa) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("rut", empresa.getRut());
        datos.put("nombre", empresa.getNombre());
        datos.put("direccion", empresa.getDireccion());
        datos.put("telefono", empresa.getTelefono());
        datos.put("rubro", empresa.getRubro());
        return datos;
    }
}
