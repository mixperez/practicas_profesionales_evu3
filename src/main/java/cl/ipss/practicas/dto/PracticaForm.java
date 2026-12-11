package cl.ipss.practicas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Objeto de transferencia de datos del formulario de práctica.
 *
 * Se usa una clase aparte en lugar de enviar la entidad Práctica al formulario
 * por tres razones:
 *
 *  1. El formulario maneja identificadores (empresaId, jefeId) y no objetos
 *     completos, que es lo que viaja realmente desde el navegador.
 *  2. Evita que alguien modifique desde el navegador campos que no debería
 *     tocar, como el estado o los datos de auditoría.
 *  3. Permite declarar validaciones con mensajes pensados para la pantalla.
 *
 * Spring MVC crea una instancia de esta clase y rellena sus atributos con los
 * campos del formulario que tengan el mismo nombre (enlace de datos).
 */
public class PracticaForm {

    /**
     * Estudiante al que pertenece la práctica.
     *
     * Solo lo elige el profesor, que puede registrar prácticas en nombre de
     * cualquier estudiante. Cuando quien registra es un estudiante, el servicio
     * ignora este campo y usa el identificador de su propia sesión, de modo que
     * no pueda crear prácticas a nombre de un compañero.
     */
    private Long estudianteId;

    @NotNull(message = "Debe seleccionar la empresa")
    private Long empresaId;

    @NotNull(message = "Debe seleccionar el jefe directo")
    private Long jefeDirectoId;

    @NotNull(message = "Debe seleccionar el profesor supervisor")
    private Long profesorId;

    @NotNull(message = "Debe indicar la fecha de inicio")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    @NotNull(message = "Debe indicar la fecha de término")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaTermino;

    @NotNull(message = "Debe describir las actividades")
    @Size(min = 20, max = 1000,
          message = "La descripción debe tener entre 20 y 1000 caracteres")
    private String descripcionActividades;

    @NotNull(message = "Debe indicar las horas comprometidas")
    @Min(value = 1, message = "Las horas deben ser mayores que cero")
    private Integer horasComprometidas;

    /** Estado y observaciones: campos que solo completa el profesor. */
    private String estado;

    @Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
    private String observacionesProfesor;

    public Long getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(Long estudianteId) {
        this.estudianteId = estudianteId;
    }

    public Long getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(Long empresaId) {
        this.empresaId = empresaId;
    }

    public Long getJefeDirectoId() {
        return jefeDirectoId;
    }

    public void setJefeDirectoId(Long jefeDirectoId) {
        this.jefeDirectoId = jefeDirectoId;
    }

    public Long getProfesorId() {
        return profesorId;
    }

    public void setProfesorId(Long profesorId) {
        this.profesorId = profesorId;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacionesProfesor() {
        return observacionesProfesor;
    }

    public void setObservacionesProfesor(String observacionesProfesor) {
        this.observacionesProfesor = observacionesProfesor;
    }
}
