package cl.ipss.practicas.seguridad;

import cl.ipss.practicas.model.Persona;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Usuario autenticado del sistema.
 *
 * Spring Security trabaja con la interfaz UserDetails. En lugar de usar la
 * implementación genérica que trae el framework, se define esta clase propia
 * que además conserva el identificador y el nombre de la persona. Así los
 * controladores pueden saber de inmediato qué estudiante inició sesión, sin
 * volver a consultar la base de datos.
 *
 * El rol se obtiene llamando a persona.getRol(). Como ese método es abstracto
 * en Persona y lo implementa cada subclase, la jerarquía de herencia es la que
 * decide los permisos: un Estudiante responde ESTUDIANTE y un Profesor,
 * PROFESOR.
 */
public class UsuarioSistema implements UserDetails {

    private final Long personaId;
    private final String email;
    private final String password;
    private final String nombreCompleto;
    private final String rol;
    private final boolean activo;

    public UsuarioSistema(Persona persona) {
        this.personaId = persona.getId();
        this.email = persona.getEmail();
        this.password = persona.getPassword();
        this.nombreCompleto = persona.getNombreCompleto();
        this.rol = persona.getRol();
        this.activo = persona.isActivo();
    }

    /**
     * Permisos del usuario. Spring Security exige el prefijo ROLE_ para que
     * las reglas escritas con hasRole("PROFESOR") funcionen.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() {
        return password;
    }

    /** El correo es el nombre de usuario con el que se inicia sesión. */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** Una persona desactivada no puede iniciar sesión. */
    @Override
    public boolean isEnabled() {
        return activo;
    }

    public Long getPersonaId() {
        return personaId;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getRol() {
        return rol;
    }

    public boolean esProfesor() {
        return "PROFESOR".equals(rol);
    }
}
