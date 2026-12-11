package cl.ipss.practicas.controller;

import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.service.EmpresaService;
import cl.ipss.practicas.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Administración de empresas y de sus supervisores.
 *
 * Toda la ruta /empresas está reservada al rol PROFESOR en la configuración de
 * seguridad, porque el catálogo de empresas es responsabilidad del colegio y no
 * de los estudiantes.
 */
@Controller
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    /** Listado del catálogo. */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("empresas", empresaService.listar());
        return "empresas/listado";
    }

    /** Formulario de empresa nueva. */
    @GetMapping("/nueva")
    public String formularioNueva(Model model) {
        model.addAttribute("empresa", new Empresa());
        return "empresas/formulario";
    }

    /** Formulario de edición de una empresa existente. */
    @GetMapping("/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("empresa", empresaService.obtener(id));
        return "empresas/formulario";
    }

    /**
     * Guarda la empresa, tanto si es nueva como si se está editando.
     *
     * Un único método sirve para ambos casos porque el formulario de edición
     * incluye el identificador en un campo oculto: cuando ese identificador
     * llega, save actualiza la fila existente; cuando llega vacío, inserta.
     */
    @PostMapping
    public String guardar(@Valid @ModelAttribute("empresa") Empresa empresa,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes flash) {

        if (resultado.hasErrors()) {
            return "empresas/formulario";
        }

        try {
            empresaService.guardar(empresa);
            flash.addFlashAttribute("exito", "La empresa fue guardada correctamente.");
            return "redirect:/empresas";

        } catch (ReglaNegocioException ex) {
            model.addAttribute("errorNegocio", ex.getMessage());
            return "empresas/formulario";
        }
    }

    /** Ficha de la empresa con sus supervisores y el formulario para agregar uno. */
    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("empresa", empresaService.obtener(id));
        model.addAttribute("jefes", empresaService.jefesDe(id));
        model.addAttribute("jefe", new JefeDirecto());
        return "empresas/detalle";
    }

    /** Agrega un supervisor a la empresa. */
    @PostMapping("/{id}/jefes")
    public String agregarJefe(@PathVariable Long id,
                              @Valid @ModelAttribute("jefe") JefeDirecto jefe,
                              BindingResult resultado,
                              Model model,
                              RedirectAttributes flash) {

        if (resultado.hasErrors()) {
            model.addAttribute("empresa", empresaService.obtener(id));
            model.addAttribute("jefes", empresaService.jefesDe(id));
            return "empresas/detalle";
        }

        empresaService.agregarJefe(id, jefe);
        flash.addFlashAttribute("exito", "El jefe directo fue agregado.");
        return "redirect:/empresas/" + id;
    }
}
