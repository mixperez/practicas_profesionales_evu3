package cl.ipss.practicas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Clase principal del Sistema de Registro de Prácticas Profesionales.
 *
 * @SpringBootApplication activa la autoconfiguración: Spring Boot detecta las
 * librerías disponibles y configura por si solo el servidor web, Thymeleaf,
 * Hibernate, MongoDB y Spring Security.
 *
 * @EnableJpaAuditing habilita la auditoría automática de JPA. Gracias a esta
 * anotación, los campos marcados con @CreatedDate, @CreatedBy, @LastModifiedDate
 * y @LastModifiedBy en la clase EntidadAuditable se rellenan solos cada vez que
 * se guarda o actualiza un registro.
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class PracticasApplication {

    public static void main(String[] args) {
        SpringApplication.run(PracticasApplication.class, args);
    }
}
