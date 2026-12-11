package cl.ipss.practicas.seguridad;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Indica a Spring Data quién es el usuario responsable de cada cambio.
 *
 * Esta pieza es la que completa la auditoría automática: cuando se guarda una
 * entidad, Spring llama a getCurrentAuditor() y escribe lo que devuelve en los
 * campos marcados con @CreatedBy y @LastModifiedBy de la clase EntidadAuditable.
 *
 * El nombre se toma del contexto de seguridad, es decir, de la sesión iniciada.
 * Cuando no hay nadie autenticado (por ejemplo, durante la carga inicial de
 * datos de ejemplo) se registra "sistema".
 */
@Component("auditorAware")
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || "anonymousUser".equals(autenticacion.getPrincipal())) {
            return Optional.of("sistema");
        }

        return Optional.of(autenticacion.getName());
    }
}
