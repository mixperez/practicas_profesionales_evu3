package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Supervisor directo del estudiante dentro de la empresa.
 *
 * Se modela como entidad propia y no como campos sueltos dentro de Práctica
 * porque un mismo jefe suele supervisar a varios estudiantes a lo largo del
 * tiempo: separarlo evita repetir su nombre y su contacto en cada registro.
 */
@Entity
@Table(name = "jefes_directos")
public class JefeDirecto extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del jefe directo es obligatorio")
    @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotBlank(message = "El cargo es obligatorio")
    @Size(max = 80, message = "El cargo no puede superar los 80 caracteres")
    @Column(nullable = false, length = 80)
    private String cargo;

    @NotBlank(message = "El correo del jefe directo es obligatorio")
    @Email(message = "Ingrese un correo válido")
    @Column(nullable = false, length = 120)
    private String email;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    @Column(nullable = false, length = 20)
    private String telefono;

    /**
     * Lado dueño de la relación con Empresa: aquí vive la clave foránea.
     * Se usa carga EAGER porque las vistas siempre muestran la empresa junto
     * al nombre del jefe.
     */
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    public JefeDirecto() {
    }

    public JefeDirecto(String nombre, String cargo, String email, String telefono) {
        this.nombre = nombre;
        this.cargo = cargo;
        this.email = email;
        this.telefono = telefono;
    }

    /** Texto usado en los desplegables: "Ana Rojas - Jefa de Operaciones". */
    public String getDescripcion() {
        return nombre + " - " + cargo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }
}
