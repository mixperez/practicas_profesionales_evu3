package cl.ipss.practicas.config;

import cl.ipss.practicas.seguridad.UsuarioDetallesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Configuración de seguridad: define quién puede entrar y a qué.
 *
 * El caso pide dos niveles de acceso. Aquí se traducen en reglas por ruta:
 *  - Los estudiantes pueden crear y leer sus propias prácticas.
 *  - Los profesores pueden además actualizar y eliminar cualquier práctica.
 *
 * Las rutas que modifican o eliminan registros quedan reservadas al rol
 * PROFESOR, de modo que el control no depende solo de ocultar botones en la
 * pantalla: aunque un estudiante escriba la dirección a mano, el servidor la
 * rechaza.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /** Las contraseñas se guardan cifradas con BCrypt, nunca en texto plano. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Conecta el servicio que carga usuarios desde la base de datos con el
     * cifrador de contraseñas, para que Spring Security pueda comprobar que la
     * clave escrita coincide con la almacenada.
     */
    @Bean
    public AuthenticationProvider authenticationProvider(UsuarioDetallesService detallesService,
                                                         PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
        proveedor.setUserDetailsService(detallesService);
        proveedor.setPasswordEncoder(passwordEncoder);
        return proveedor;
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Recursos públicos: la hoja de estilos y la pantalla de ingreso
                .requestMatchers("/css/**", "/login", "/error").permitAll()

                // Solo el profesor puede modificar, evaluar o eliminar
                .requestMatchers("/practicas/*/editar").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.POST, "/practicas/*/editar").hasRole("PROFESOR")
                .requestMatchers(HttpMethod.POST, "/practicas/*/eliminar").hasRole("PROFESOR")
                .requestMatchers("/auditoria/**").hasRole("PROFESOR")
                .requestMatchers("/empresas/**").hasRole("PROFESOR")

                // El resto exige simplemente haber iniciado sesión
                .anyRequest().authenticated())

            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/practicas", true)
                .failureUrl("/login?error")
                .permitAll())

            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?salida")
                .permitAll())

            // Cabeceras de seguridad del navegador
            .headers(h -> h
                .frameOptions(f -> f.sameOrigin())
                .httpStrictTransportSecurity(hsts -> hsts
                        .includeSubDomains(true)
                        .maxAgeInSeconds(31536000)));

        return http.build();
    }
}
