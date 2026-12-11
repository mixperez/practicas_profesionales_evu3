package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Estudiante egresado que realiza una práctica profesional.
 *
 * Hereda de Persona todos los datos comunes. Con la estrategia JOINED, esta
 * clase genera la tabla "estudiantes", que solo contiene sus columnas propias
 * más el id que la une a la tabla "personas".
 *
 * @PrimaryKeyJoinColumn indica el nombre de esa columna de union.
 */
@Entity
@Table(name = "estudiantes")
@PrimaryKeyJoinColumn(name = "persona_id")
public class Estudiante extends Persona {

    /**
     * Especialidad técnico profesional que cursó el estudiante.
     * Es obligatoria, algo que la estrategia SINGLE_TABLE no permitiría exigir.
     */
    @NotBlank(message = "La carrera es obligatoria")
    @Size(max = 100, message = "La carrera no puede superar los 100 caracteres")
    @Column(nullable = false, length = 100)
    private String carrera;

    @NotNull(message = "El año de egreso es obligatorio")
    @Min(value = 2000, message = "El año de egreso debe ser posterior al 2000")
    @Max(value = 2100, message = "El año de egreso no es válido")
    @Column(name = "anio_egreso", nullable = false)
    private Integer anioEgreso;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 150, message = "La dirección no puede superar los 150 caracteres")
    @Column(nullable = false, length = 150)
    private String direccion;

    public Estudiante() {
    }

    public Estudiante(String rut, String nombres, String apellidos, String email,
                      String telefono, String password, String carrera,
                      Integer anioEgreso, String direccion) {
        super(rut, nombres, apellidos, email, telefono, password);
        this.carrera = carrera;
        this.anioEgreso = anioEgreso;
        this.direccion = direccion;
    }

    /**
     * Implementación del método abstracto de Persona.
     * Spring Security usara este valor para decidir a que páginas puede entrar.
     */
    @Override
    public String getRol() {
        return "ESTUDIANTE";
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public Integer getAnioEgreso() {
        return anioEgreso;
    }

    public void setAnioEgreso(Integer anioEgreso) {
        this.anioEgreso = anioEgreso;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}
