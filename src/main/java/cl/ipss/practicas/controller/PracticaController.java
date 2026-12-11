package cl.ipss.practicas.controller;

import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Practica;
import cl.ipss.practicas.seguridad.UsuarioSistema;
import cl.ipss.practicas.service.AuditoriaService;
import cl.ipss.practicas.service.PracticaService;
import cl.ipss.practicas.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador de las prácticas profesionales. Resuelve el CRUD completo y
 * aplica la diferencia entre los dos perfiles de usuario.
 *
 * La misma dirección atiende a ambos perfiles y el controlador decide qué
 * mostrar según quién inició sesión:
 *
 *  - ESTUDIANTE: crea prácticas a su nombre y lee solo las suyas.
 *  - PROFESOR:   crea prácticas para cualquier estudiante, lee todas, y además
 *                actualiza y elimina.
 *
 * @AuthenticationPrincipal inyecta el usuario autenticado en el método, sin
 * necesidad de consultar el contexto de seguridad a mano.
 */
@Controller
@RequestMapping("/practicas")
public class PracticaController {

    private final PracticaService practicaService;
    private final AuditoriaService auditoriaService;

    public PracticaController(PracticaService practicaService, AuditoriaService auditoriaService) {
        this.practicaService = practicaService;
        this.auditoriaService = auditoriaService;
    }

    /** Estados disponibles en todas las vistas de este controlador. */
    @ModelAttribute("estados")
    public EstadoPractica[] estados() {
        return EstadoPractica.values();
    }

    // ------------------------------------------------------------------
    // LEER
    // ------------------------------------------------------------------

    /**
     * Listado de prácticas. El contenido depende del perfil del usuario.
     */
    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioSistema usuario,
                         @RequestParam(required = false) String estado,
                         @RequestParam(required = false) String texto,
                         Model model) {

        List<Practica> practicas;

        if (usuario.esProfesor()) {
            // El profesor ve todas, con filtros por estado y por texto libre
            EstadoPractica filtro = (estado == null || estado.isBlank())
                    ? null : EstadoPractica.valueOf(estado);

            practicas = practicaService.listarParaProfesor(filtro, texto);

            model.addAttribute("resumen", practicaService.resumenPorEstado());
            model.addAttribute("estadoSeleccionado", estado);
            model.addAttribute("texto", texto);
        } else {
            // El estudiante solo ve las suyas
            practicas = practicaService.listarDeEstudiante(usuario.getPersonaId());
        }

        model.addAttribute("practicas", practicas);
        return "practicas/listado";
    }

    /** Ficha de una práctica. El estudiante solo puede abrir las propias. */
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id,
                      @AuthenticationPrincipal UsuarioSistema usuario,
                      Model model) {

        Practica practica = usuario.esProfesor()
                ? practicaService.obtener(id)
                : practicaService.obtenerDeEstudiante(id, usuario.getPersonaId());

        model.addAttribute("practica", practica);

        // El historial de cambios de este registro, leido desde MongoDB
        if (usuario.esProfesor()) {
            model.addAttribute("historial", auditoriaService.historialDe("Practica", id));
        }

        return "practicas/detalle";
    }

    // ------------------------------------------------------------------
    // CREAR
    // ------------------------------------------------------------------

    /** Formulario de registro, disponible para los dos perfiles. */
    @GetMapping("/nueva")
    public String formularioNueva(@AuthenticationPrincipal UsuarioSistema usuario, Model model) {
        model.addAttribute("practicaForm", new PracticaForm());
        cargarListas(model, usuario);
        return "practicas/formulario";
    }

    /**
     * Guarda la práctica nueva.
     *
     * Si quien registra es un estudiante, el identificador se toma de su propia
     * sesión y NO del formulario: así no puede registrar una práctica a nombre
     * de otro compañero aunque modifique el campo oculto.
     */
    @PostMapping
    public String crear(@Valid @ModelAttribute("practicaForm") PracticaForm form,
                        BindingResult resultado,
                        @AuthenticationPrincipal UsuarioSistema usuario,
                        Model model,
                        RedirectAttributes flash) {

        Long estudianteId = usuario.esProfesor() ? form.getEstudianteId() : usuario.getPersonaId();

        if (usuario.esProfesor() && estudianteId == null) {
            resultado.rejectValue("estudianteId", "requerido", "Debe seleccionar el estudiante");
        }

        if (resultado.hasErrors()) {
            cargarListas(model, usuario);
            return "practicas/formulario";
        }

        try {
            Practica practica = practicaService.crear(form, estudianteId);
            flash.addFlashAttribute("exito", "La práctica fue registrada correctamente.");
            return "redirect:/practicas/" + practica.getId();

        } catch (ReglaNegocioException ex) {
            model.addAttribute("errorNegocio", ex.getMessage());
            cargarListas(model, usuario);
            return "practicas/formulario";
        }
    }

    // ------------------------------------------------------------------
    // ACTUALIZAR (solo profesor)
    // ------------------------------------------------------------------

    /**
     * Formulario de edición.
     *
     * La configuración de seguridad ya restringe esta ruta al rol PROFESOR, de
     * modo que un estudiante recibe un error de acceso aunque escriba la
     * dirección a mano.
     */
    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id,
                                   @AuthenticationPrincipal UsuarioSistema usuario,
                                   Model model) {

        Practica practica = practicaService.obtener(id);
        model.addAttribute("practicaForm", formularioDesde(practica));
        model.addAttribute("practica", practica);
        cargarListas(model, usuario);
        return "practicas/editar";
    }

    /** Guarda los cambios de la práctica. */
    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id,
                         @Valid @ModelAttribute("practicaForm") PracticaForm form,
                         BindingResult resultado,
                         @AuthenticationPrincipal UsuarioSistema usuario,
                         Model model,
                         RedirectAttributes flash) {

        if (resultado.hasErrors()) {
            model.addAttribute("practica", practicaService.obtener(id));
            cargarListas(model, usuario);
            return "practicas/editar";
        }

        try {
            practicaService.actualizar(id, form);
            flash.addFlashAttribute("exito", "La práctica fue actualizada.");
            return "redirect:/practicas/" + id;

        } catch (ReglaNegocioException ex) {
            model.addAttribute("practica", practicaService.obtener(id));
            model.addAttribute("errorNegocio", ex.getMessage());
            cargarListas(model, usuario);
            return "practicas/editar";
        }
    }

    // ------------------------------------------------------------------
    // ELIMINAR (solo profesor)
    // ------------------------------------------------------------------

    /**
     * Elimina la práctica.
     *
     * Se expone como POST y no como GET porque modifica datos: un enlace GET
     * podría dispararse por accidente al ser visitado o precargado.
     */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        practicaService.eliminar(id);
        flash.addFlashAttribute("exito", "La práctica fue eliminada del sistema.");
        return "redirect:/practicas";
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------

    /** Carga los desplegables que necesitan los formularios. */
    private void cargarListas(Model model, UsuarioSistema usuario) {
        model.addAttribute("empresas", practicaService.empresasDisponibles());
        model.addAttribute("jefes", practicaService.jefesDisponibles());
        model.addAttribute("profesores", practicaService.profesoresDisponibles());

        // La lista de estudiantes solo tiene sentido para el profesor
        if (usuario.esProfesor()) {
            model.addAttribute("estudiantes", practicaService.estudiantesDisponibles());
        }
    }

    /** Rellena el formulario con los valores actuales de la práctica. */
    private PracticaForm formularioDesde(Practica practica) {
        PracticaForm form = new PracticaForm();
        form.setEstudianteId(practica.getEstudiante().getId());
        form.setEmpresaId(practica.getEmpresa().getId());
        form.setJefeDirectoId(practica.getJefeDirecto().getId());
        form.setProfesorId(practica.getProfesorSupervisor().getId());
        form.setFechaInicio(practica.getFechaInicio());
        form.setFechaTermino(practica.getFechaTermino());
        form.setDescripcionActividades(practica.getDescripcionActividades());
        form.setHorasComprometidas(practica.getHorasComprometidas());
        form.setEstado(practica.getEstado().name());
        form.setObservacionesProfesor(practica.getObservacionesProfesor());
        return form;
    }
}
