package cl.ipss.practicas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de la pantalla de ingreso.
 *
 * Spring Security se encarga de procesar el envío del formulario; este
 * controlador solo muestra la página. La raíz del sitio redirige al listado de
 * prácticas, que a su vez exige haber iniciado sesión.
 */
@Controller
public class AutenticacionController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/practicas";
    }
}
