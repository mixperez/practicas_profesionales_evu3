package cl.ipss.practicas.service;

import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.Practica;
import cl.ipss.practicas.model.Profesor;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PracticaRepository;
import cl.ipss.practicas.repository.ProfesorRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lógica de negocio de las prácticas profesionales. Es el corazón del sistema.
 *
 * Esta capa cumple tres funciones:
 *
 *  1. Separar la lógica del acceso a datos: los controladores no hablan con los
 *     repositorios, y los repositorios no saben de reglas.
 *  2. Aplicar las reglas del colegio: fechas coherentes, sin prácticas que se
 *     crucen, el jefe debe pertenecer a la empresa elegida, etc.
 *  3. Delimitar las TRANSACCIONES. Cada método que escribe lleva @Transactional,
 *     de modo que la validación, el guardado y el registro en la bitácora
 *     ocurren como una sola unidad: si algo falla, no queda nada a medias.
 */
@Service
public class PracticaService {

    private final PracticaRepository practicaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeRepository;
    private final AuditoriaService auditoria;

    /** Duración mínima exigida por el colegio, configurable sin tocar el código. */
    private final int diasMinimos;

    /** Identificador imposible que se envía cuando no hay práctica que excluir. */
    private static final Long SIN_EXCLUSION = -1L;

    public PracticaService(PracticaRepository practicaRepository,
                           EstudianteRepository estudianteRepository,
                           ProfesorRepository profesorRepository,
                           EmpresaRepository empresaRepository,
                           JefeDirectoRepository jefeRepository,
                           AuditoriaService auditoria,
                           @Value("${practicas.duracion-minima-dias}") int diasMinimos) {
        this.practicaRepository = practicaRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
        this.empresaRepository = empresaRepository;
        this.jefeRepository = jefeRepository;
        this.auditoria = auditoria;
        this.diasMinimos = diasMinimos;
    }

    // ------------------------------------------------------------------
    // LEER
    // ------------------------------------------------------------------

    /**
     * Listado del profesor, con filtros opcionales.
     * readOnly = true permite a Hibernate optimizar: no prepara el seguimiento
     * de cambios porque sabe que esta transacción no escribe nada.
     */
    @Transactional(readOnly = true)
    public List<Practica> listarParaProfesor(EstadoPractica estado, String texto) {
        String busqueda = (texto == null) ? "" : texto.trim();

        if (estado == null) {
            return practicaRepository.filtrarPorTexto(busqueda);
        }
        return practicaRepository.filtrarPorEstadoYTexto(estado, busqueda);
    }

    /** Listado del estudiante: solamente sus propias prácticas. */
    @Transactional(readOnly = true)
    public List<Practica> listarDeEstudiante(Long estudianteId) {
        return practicaRepository.buscarPorEstudiante(estudianteId);
    }

    /** Ficha de una práctica, con todas sus relaciones cargadas. */
    @Transactional(readOnly = true)
    public Practica obtener(Long id) {
        return practicaRepository.buscarConDetalle(id)
                .orElseThrow(() -> new ReglaNegocioException("La práctica indicada no existe."));
    }

    /**
     * Ficha de una práctica comprobando que el estudiante sea su dueño.
     * Evita que un estudiante vea la práctica de un compañero escribiendo otro
     * identificador en la dirección del navegador.
     */
    @Transactional(readOnly = true)
    public Practica obtenerDeEstudiante(Long id, Long estudianteId) {
        Practica practica = obtener(id);
        if (!practica.getEstudiante().getId().equals(estudianteId)) {
            throw new ReglaNegocioException("Esta práctica no le pertenece.");
        }
        return practica;
    }

    // ------------------------------------------------------------------
    // CREAR
    // ------------------------------------------------------------------

    /**
     * Registra una práctica nueva.
     *
     * @param form          datos del formulario
     * @param estudianteId  estudiante al que se asigna la práctica
     */
    @Transactional
    public Practica crear(PracticaForm form, Long estudianteId) {
        Practica practica = new Practica();

        aplicarDatos(practica, form, estudianteId, SIN_EXCLUSION);
        practica.setEstado(estadoSegunFechas(practica.getFechaInicio(), practica.getFechaTermino()));

        Practica guardada = practicaRepository.save(practica);

        auditoria.registrar("Practica", guardada.getId(), AuditoriaService.CREAR,
                resumen(guardada), datosDe(guardada));

        return guardada;
    }

    // ------------------------------------------------------------------
    // ACTUALIZAR
    // ------------------------------------------------------------------

    /**
     * Actualiza una práctica existente. Es una operación exclusiva del profesor,
     * restringida también a nivel de ruta en la configuración de seguridad.
     */
    @Transactional
    public Practica actualizar(Long id, PracticaForm form) {
        Practica practica = obtener(id);

        // El estudiante de una práctica no cambia al editar: se conserva el
        // que tenía, para no transformar el registro en otro distinto.
        aplicarDatos(practica, form, practica.getEstudiante().getId(), id);

        // El estado y las observaciones son campos propios del profesor.
        if (form.getEstado() != null && !form.getEstado().isBlank()) {
            practica.setEstado(EstadoPractica.valueOf(form.getEstado()));
        }
        practica.setObservacionesProfesor(form.getObservacionesProfesor());

        Practica guardada = practicaRepository.save(practica);

        auditoria.registrar("Practica", guardada.getId(), AuditoriaService.ACTUALIZAR,
                resumen(guardada), datosDe(guardada));

        return guardada;
    }

    // ------------------------------------------------------------------
    // ELIMINAR
    // ------------------------------------------------------------------

    /**
     * Elimina una práctica. También es exclusiva del profesor.
     *
     * Antes de borrar se guarda el registro en la bitácora de MongoDB: una vez
     * eliminada la fila, la base relacional ya no conserva rastro de ella, y la
     * bitácora es lo único que permite saber que existió y quién la eliminó.
     */
    @Transactional
    public void eliminar(Long id) {
        Practica practica = obtener(id);

        auditoria.registrar("Practica", practica.getId(), AuditoriaService.ELIMINAR,
                resumen(practica), datosDe(practica));

        practicaRepository.delete(practica);
    }

    // ------------------------------------------------------------------
    // Reglas de negocio y utilidades privadas
    // ------------------------------------------------------------------

    /**
     * Copia los datos del formulario a la entidad, validando las reglas.
     * Se usa tanto al crear como al actualizar, para no repetir validaciones.
     */
    private void aplicarDatos(Practica practica, PracticaForm form,
                              Long estudianteId, Long idExcluido) {

        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new ReglaNegocioException("El estudiante indicado no existe."));

        Empresa empresa = empresaRepository.findById(form.getEmpresaId())
                .orElseThrow(() -> new ReglaNegocioException("La empresa indicada no existe."));

        JefeDirecto jefe = jefeRepository.findById(form.getJefeDirectoId())
                .orElseThrow(() -> new ReglaNegocioException("El jefe directo indicado no existe."));

        Profesor profesor = profesorRepository.findById(form.getProfesorId())
                .orElseThrow(() -> new ReglaNegocioException("El profesor indicado no existe."));

        // Regla: el jefe directo debe trabajar en la empresa seleccionada.
        if (!jefe.getEmpresa().getId().equals(empresa.getId())) {
            throw new ReglaNegocioException(
                    "El jefe directo seleccionado no pertenece a la empresa " + empresa.getNombre() + ".");
        }

        validarFechas(form.getFechaInicio(), form.getFechaTermino());

        // Regla: un estudiante no puede tener dos prácticas al mismo tiempo.
        if (practicaRepository.existeSolapamiento(estudiante.getId(),
                form.getFechaInicio(), form.getFechaTermino(), idExcluido)) {
            throw new ReglaNegocioException(
                    "El estudiante ya tiene otra práctica registrada en esas fechas.");
        }

        practica.setEstudiante(estudiante);
        practica.setEmpresa(empresa);
        practica.setJefeDirecto(jefe);
        practica.setProfesorSupervisor(profesor);
        practica.setFechaInicio(form.getFechaInicio());
        practica.setFechaTermino(form.getFechaTermino());
        practica.setDescripcionActividades(form.getDescripcionActividades().trim());
        practica.setHorasComprometidas(form.getHorasComprometidas());
    }

    /** Reglas sobre el periodo de la práctica. */
    private void validarFechas(LocalDate inicio, LocalDate termino) {
        if (inicio == null || termino == null) {
            throw new ReglaNegocioException("Debe indicar las fechas de inicio y término.");
        }
        if (!termino.isAfter(inicio)) {
            throw new ReglaNegocioException(
                    "La fecha de término debe ser posterior a la fecha de inicio.");
        }

        long dias = ChronoUnit.DAYS.between(inicio, termino) + 1;
        if (dias < diasMinimos) {
            throw new ReglaNegocioException(
                    "La práctica debe durar al menos " + diasMinimos + " días corridos.");
        }
    }

    /** Estado inicial de una práctica recién registrada, según sus fechas. */
    private EstadoPractica estadoSegunFechas(LocalDate inicio, LocalDate termino) {
        LocalDate hoy = LocalDate.now();

        if (hoy.isBefore(inicio)) {
            return EstadoPractica.PENDIENTE;
        }
        if (hoy.isAfter(termino)) {
            return EstadoPractica.FINALIZADA;
        }
        return EstadoPractica.EN_CURSO;
    }

    /** Resumen legible que se guarda en la bitácora. */
    private String resumen(Practica practica) {
        return "Práctica de " + practica.getEstudiante().getNombreCompleto()
                + " en " + practica.getEmpresa().getNombre();
    }

    /**
     * Valores del registro que se guardan en el documento de auditoría.
     * Se usa LinkedHashMap para conservar el orden de los campos al mostrarlos.
     */
    private Map<String, Object> datosDe(Practica practica) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("estudiante", practica.getEstudiante().getNombreCompleto());
        datos.put("rutEstudiante", practica.getEstudiante().getRut());
        datos.put("carrera", practica.getEstudiante().getCarrera());
        datos.put("empresa", practica.getEmpresa().getNombre());
        datos.put("jefeDirecto", practica.getJefeDirecto().getNombre());
        datos.put("profesorSupervisor", practica.getProfesorSupervisor().getNombreCompleto());
        datos.put("fechaInicio", String.valueOf(practica.getFechaInicio()));
        datos.put("fechaTermino", String.valueOf(practica.getFechaTermino()));
        datos.put("horasComprometidas", practica.getHorasComprometidas());
        datos.put("estado", practica.getEstado().name());
        return datos;
    }

    // ------------------------------------------------------------------
    // Datos de apoyo para los formularios
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<Estudiante> estudiantesDisponibles() {
        return estudianteRepository.findByActivoTrueOrderByApellidosAscNombresAsc();
    }

    @Transactional(readOnly = true)
    public List<Profesor> profesoresDisponibles() {
        return profesorRepository.findByActivoTrueOrderByApellidosAscNombresAsc();
    }

    @Transactional(readOnly = true)
    public List<Empresa> empresasDisponibles() {
        return empresaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<JefeDirecto> jefesDisponibles() {
        return jefeRepository.findAllByOrderByNombreAsc();
    }

    /** Totales por estado, para el resumen del panel del profesor. */
    @Transactional(readOnly = true)
    public Map<EstadoPractica, Long> resumenPorEstado() {
        Map<EstadoPractica, Long> resumen = new LinkedHashMap<>();
        for (EstadoPractica estado : EstadoPractica.values()) {
            resumen.put(estado, practicaRepository.countByEstado(estado));
        }
        return resumen;
    }
}
