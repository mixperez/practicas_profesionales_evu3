package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Práctica profesional. Es la entidad central del sistema y relaciona a las
 * demás: el estudiante que la realiza, la empresa que lo recibe, el jefe que lo
 * supervisa dentro de la empresa y el profesor del colegio que hace seguimiento.
 *
 * Las cuatro son relaciones muchos a uno: un estudiante puede tener más de una
 * práctica, una empresa recibe a muchos estudiantes y un profesor supervisa
 * varias prácticas a la vez.
 */
@Entity
@Table(name = "practicas")
public class Practica extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Estudiante que realiza la práctica. */
    @NotNull(message = "Debe indicar el estudiante")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    /** Empresa donde se desarrolla. */
    @NotNull(message = "Debe indicar la empresa")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    /** Supervisor dentro de la empresa. */
    @NotNull(message = "Debe indicar el jefe directo")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "jefe_directo_id", nullable = false)
    private JefeDirecto jefeDirecto;

    /** Profesor del colegio encargado del seguimiento. */
    @NotNull(message = "Debe indicar el profesor supervisor")
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "profesor_id", nullable = false)
    private Profesor profesorSupervisor;

    @NotNull(message = "Debe indicar la fecha de inicio")
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @NotNull(message = "Debe indicar la fecha de término")
    @Column(name = "fecha_termino", nullable = false)
    private LocalDate fechaTermino;

    @NotBlank(message = "Debe describir las actividades a realizar")
    @Size(min = 20, max = 1000,
          message = "La descripción debe tener entre 20 y 1000 caracteres")
    @Column(name = "descripcion_actividades", nullable = false, length = 1000)
    private String descripcionActividades;

    @NotNull(message = "Debe indicar las horas comprometidas")
    @Min(value = 1, message = "Las horas deben ser mayores que cero")
    @Column(name = "horas_comprometidas", nullable = false)
    private Integer horasComprometidas;

    /** EnumType.STRING guarda el texto de la constante, no su posición. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPractica estado = EstadoPractica.PENDIENTE;

    /** Observaciones que agrega el profesor al evaluar la práctica. */
    @Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
    @Column(length = 500)
    private String observacionesProfesor;

    /**
     * Control de concurrencia optimista. Hibernate incrementa este número en
     * cada actualización: si dos profesores editan la misma práctica a la vez,
     * el segundo recibe un error en lugar de sobrescribir el cambio del primero.
     */
    @Version
    private Long version;

    public Practica() {
    }

    /** Duración en días, calculada a partir de las fechas. */
    public long getDuracionEnDias() {
        if (fechaInicio == null || fechaTermino == null) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaTermino) + 1;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public JefeDirecto getJefeDirecto() {
        return jefeDirecto;
    }

    public void setJefeDirecto(JefeDirecto jefeDirecto) {
        this.jefeDirecto = jefeDirecto;
    }

    public Profesor getProfesorSupervisor() {
        return profesorSupervisor;
    }

    public void setProfesorSupervisor(Profesor profesorSupervisor) {
        this.profesorSupervisor = profesorSupervisor;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getDescripcionActividades() {
        return descripcionActividades;
    }

    public void setDescripcionActividades(String descripcionActividades) {
        this.descripcionActividades = descripcionActividades;
    }

    public Integer getHorasComprometidas() {
        return horasComprometidas;
    }

    public void setHorasComprometidas(Integer horasComprometidas) {
        this.horasComprometidas = horasComprometidas;
    }

    public EstadoPractica getEstado() {
        return estado;
    }

    public void setEstado(EstadoPractica estado) {
        this.estado = estado;
    }

    public String getObservacionesProfesor() {
        return observacionesProfesor;
    }

    public void setObservacionesProfesor(String observacionesProfesor) {
        this.observacionesProfesor = observacionesProfesor;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
