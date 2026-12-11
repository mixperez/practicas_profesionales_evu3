package cl.ipss.practicas.model;

import cl.ipss.practicas.validacion.RutValido;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Clase base de las personas del sistema: estudiantes y profesores.
 *
 * Esta es la SEGUNDA forma de herencia del proyecto y la más importante:
 * @Inheritance(strategy = InheritanceType.JOINED).
 *
 * Con la estrategia JOINED, cada clase de la jerarquía tiene su propia tabla:
 *
 *   personas      -> columnas comunes (rut, nombres, apellidos, email...)
 *   estudiantes   -> columnas propias (carrera, año de egreso...) + id
 *   profesores    -> columnas propias (departamento, cargo...)      + id
 *
 * Las tablas hijas se unen a la tabla padre por la clave primaria. Se eligió
 * esta estrategia, y no SINGLE_TABLE, por dos razones:
 *
 *  1. Integridad: con SINGLE_TABLE todas las columnas de las subclases deben
 *     admitir valores nulos, porque una misma fila sirve para ambos tipos. Con
 *     JOINED se puede exigir que la carrera de un estudiante sea obligatoria.
 *  2. Claridad del modelo: el esquema resultante está normalizado y se entiende
 *     al leer el diagrama, sin columnas que solo aplican a la mitad de las filas.
 *
 * El costo es que las consultas hacen un JOIN entre las tablas, lo que para el
 * volumen de datos de un colegio es despreciable.
 */
@Entity
@Table(name = "personas")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Persona extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** RUT chileno. Se valida el dígito verificador con la anotación propia. */
    @NotBlank(message = "El RUT es obligatorio")
    @RutValido
    @Column(nullable = false, unique = true, length = 15)
    private String rut;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
    @Column(nullable = false, length = 80)
    private String nombres;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 80, message = "El apellido no puede superar los 80 caracteres")
    @Column(nullable = false, length = 80)
    private String apellidos;

    /** Correo institucional. Sirve además como nombre de usuario para entrar. */
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo válido")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    @Column(nullable = false, length = 20)
    private String telefono;

    /** Clave cifrada con BCrypt. Nunca se guarda en texto plano. */
    @Column(nullable = false, length = 100)
    private String password;

    /** Permite desactivar a una persona sin borrar su historial. */
    @Column(nullable = false)
    private boolean activo = true;

    protected Persona() {
    }

    protected Persona(String rut, String nombres, String apellidos,
                      String email, String telefono, String password) {
        this.rut = rut;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.password = password;
    }

    /**
     * Rol de seguridad de la persona.
     *
     * Es un método abstracto: cada subclase responde el suyo. Gracias a esto el
     * sistema de autenticación no necesita preguntar de qué tipo es la persona,
     * simplemente le pide su rol y la propia jerarquía resuelve la respuesta.
     */
    public abstract String getRol();

    /** Nombre completo, usado en las vistas y en la bitácora de auditoría. */
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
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

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
