package cl.ipss.practicas.controller;

import cl.ipss.practicas.service.ReglaNegocioException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejador global de errores de negocio.
 *
 * @ControllerAdvice aplica a todos los controladores: cuando alguno lanza una
 * ReglaNegocioException, Spring llama a este método en vez de mostrar la página
 * de error del servidor. Así los controladores no repiten bloques try/catch
 * para los casos que solo deben informarse al usuario.
 */
@ControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ReglaNegocioException.class)
    public String manejarReglaNegocio(ReglaNegocioException ex, Model model) {
        model.addAttribute("mensajeError", ex.getMessage());
        return "error-negocio";
    }
}
