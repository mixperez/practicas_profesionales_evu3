package cl.ipss.practicas.seguridad;

import cl.ipss.practicas.model.Persona;
import cl.ipss.practicas.repository.PersonaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga el usuario desde la base de datos cuando alguien inicia sesión.
 *
 * Spring Security llama a loadUserByUsername con lo que la persona escribió en
 * el formulario. Aquí se busca esa persona por su correo y se envuelve en un
 * UsuarioSistema.
 *
 * Es importante que la búsqueda se haga sobre PersonaRepository, el repositorio
 * de la clase padre: devuelve tanto estudiantes como profesores, cada uno ya
 * instanciado en su tipo concreto, de modo que un único formulario de ingreso
 * sirve para los dos perfiles.
 */
@Service
public class UsuarioDetallesService implements UserDetailsService {

    private final PersonaRepository personaRepository;

    public UsuarioDetallesService(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Persona persona = personaRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe un usuario con el correo " + email));

        return new UsuarioSistema(persona);
    }
}
