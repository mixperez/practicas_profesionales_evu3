package cl.ipss.practicas.controller;

import cl.ipss.practicas.service.AuditoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Pantalla de auditoría: muestra la bitácora guardada en MongoDB.
 *
 * Es la vista que permite al colegio responder quién agregó, modificó o
 * eliminó cada registro y cuándo lo hizo. Está reservada al rol PROFESOR.
 */
@Controller
@RequestMapping("/auditoria")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public String bitacora(Model model) {
        // Si MongoDB no está disponible se avisa en pantalla en lugar de fallar
        boolean disponible = auditoriaService.bitacoraDisponible();

        model.addAttribute("disponible", disponible);
        model.addAttribute("movimientos", disponible ? auditoriaService.ultimosMovimientos() : java.util.List.of());
        return "auditoria/bitacora";
    }
}
