package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Profesor del colegio, encargado de supervisar las practicas.
 *
 * Es la segunda subclase de Persona. Su tabla "profesores" guarda solo sus
 * campos propios; el rut, el nombre y el correo viven en la tabla "personas".
 *
 * A diferencia del estudiante, el profesor tiene permisos para actualizar y
 * eliminar registros, lo que se resuelve con el rol que devuelve getRol().
 */
@Entity
@Table(name = "profesores")
@PrimaryKeyJoinColumn(name = "persona_id")
public class Profesor extends Persona {

    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 100, message = "El departamento no puede superar los 100 caracteres")
    @Column(nullable = false, length = 100)
    private String departamento;

    @NotBlank(message = "El cargo es obligatorio")
    @Size(max = 80, message = "El cargo no puede superar los 80 caracteres")
    @Column(nullable = false, length = 80)
    private String cargo;

    public Profesor() {
    }

    public Profesor(String rut, String nombres, String apellidos, String email,
                    String telefono, String password, String departamento, String cargo) {
        super(rut, nombres, apellidos, email, telefono, password);
        this.departamento = departamento;
        this.cargo = cargo;
    }

    @Override
    public String getRol() {
        return "PROFESOR";
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
}
