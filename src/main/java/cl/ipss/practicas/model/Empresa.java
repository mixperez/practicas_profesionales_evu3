package cl.ipss.practicas.model;

import cl.ipss.practicas.validacion.RutValido;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Empresa donde el estudiante realiza su práctica.
 *
 * Mantiene una relación uno a muchos con JefeDirecto: una empresa puede tener
 * varios supervisores registrados, uno por cada área o turno.
 */
@Entity
@Table(name = "empresas")
public class Empresa extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El RUT de la empresa es obligatorio")
    @RutValido
    @Column(nullable = false, unique = true, length = 15)
    private String rut;

    @NotBlank(message = "El nombre de la empresa es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 150, message = "La dirección no puede superar los 150 caracteres")
    @Column(nullable = false, length = 150)
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    @Column(nullable = false, length = 20)
    private String telefono;

    @Email(message = "Ingrese un correo válido")
    @Column(length = 120)
    private String email;

    @NotBlank(message = "El rubro es obligatorio")
    @Size(max = 80, message = "El rubro no puede superar los 80 caracteres")
    @Column(nullable = false, length = 80)
    private String rubro;

    /**
     * Relación uno a muchos con los jefes directos.
     *
     * mappedBy indica que el dueño de la relación es el campo "empresa" de la
     * clase JefeDirecto, es decir, la clave foránea vive en la tabla de jefes.
     * CascadeType.ALL con orphanRemoval hace que al eliminar una empresa se
     * eliminen también sus supervisores, que no tienen sentido por separado.
     */
    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JefeDirecto> jefes = new ArrayList<>();

    public Empresa() {
    }

    public Empresa(String rut, String nombre, String direccion, String telefono,
                   String email, String rubro) {
        this.rut = rut;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.rubro = rubro;
    }

    /** Agrega un jefe manteniendo los dos lados de la relación sincronizados. */
    public void agregarJefe(JefeDirecto jefe) {
        jefes.add(jefe);
        jefe.setEmpresa(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public List<JefeDirecto> getJefes() {
        return jefes;
    }

    public void setJefes(List<JefeDirecto> jefes) {
        this.jefes = jefes;
    }
}
