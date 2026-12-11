package cl.ipss.practicas.config;

import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.Practica;
import cl.ipss.practicas.model.Profesor;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.PracticaRepository;
import cl.ipss.practicas.repository.ProfesorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

/**
 * Carga datos de ejemplo al iniciar la aplicación: profesores, estudiantes,
 * empresas con sus supervisores y algunas prácticas ya registradas.
 *
 * @Profile("dev") hace que esta clase se active únicamente en desarrollo. En
 * producción no se ejecuta, de modo que nunca se insertan datos ficticios en
 * la base de datos real.
 *
 * Las claves se guardan cifradas con BCrypt, igual que las de cualquier
 * usuario creado después.
 */
@Configuration
@Profile("dev")
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarDatos(ProfesorRepository profesores,
                                  EstudianteRepository estudiantes,
                                  EmpresaRepository empresas,
                                  PracticaRepository practicas,
                                  PasswordEncoder encoder) {
        return args -> {

            // ---- Profesores -------------------------------------------------
            Profesor supervisor = profesores.save(new Profesor(
                    "15.482.937-7", "Carmen", "Riquelme Soto",
                    "carmen.riquelme@colegio.cl", "+56 9 7412 8856",
                    encoder.encode("profesor123"),
                    "Especialidad Administración", "Coordinadora de prácticas"));

            Profesor jefeCarrera = profesores.save(new Profesor(
                    "12.903.445-9", "Rodrigo", "Vera Pinto",
                    "rodrigo.vera@colegio.cl", "+56 9 6654 1203",
                    encoder.encode("profesor123"),
                    "Especialidad Mecánica", "Jefe de especialidad"));

            // ---- Estudiantes ------------------------------------------------
            Estudiante ana = estudiantes.save(new Estudiante(
                    "21.336.472-3", "Ana", "Montero Lagos",
                    "ana.montero@colegio.cl", "+56 9 5521 7788",
                    encoder.encode("alumno123"),
                    "Técnico en Administración", 2026, "Pasaje Los Aromos 455, Maipú"));

            Estudiante bruno = estudiantes.save(new Estudiante(
                    "22.107.884-5", "Bruno", "Cárdenas Rojas",
                    "bruno.cardenas@colegio.cl", "+56 9 3390 2245",
                    encoder.encode("alumno123"),
                    "Técnico en Mecánica Automotriz", 2026, "Av. Central 1290, Puente Alto"));

            estudiantes.save(new Estudiante(
                    "21.998.203-8", "Camila", "Fuentes Olivares",
                    "camila.fuentes@colegio.cl", "+56 9 8812 4477",
                    encoder.encode("alumno123"),
                    "Técnico en Administración", 2026, "Los Nogales 78, La Florida"));

            // ---- Empresas con sus jefes directos ----------------------------
            Empresa constructora = new Empresa(
                    "76.543.210-3", "Constructora Andes Ltda.",
                    "Av. Apoquindo 4500, Las Condes", "+56 2 2456 7890",
                    "contacto@constructoraandes.cl", "Construccion");
            JefeDirecto jefeConstructora = new JefeDirecto(
                    "Patricia Núñez Vidal", "Jefa de Administración",
                    "patricia.nunez@constructoraandes.cl", "+56 9 7788 1122");
            constructora.agregarJefe(jefeConstructora);
            constructora = empresas.save(constructora);

            Empresa taller = new Empresa(
                    "77.112.398-8", "Automotriz del Sur SpA",
                    "Camino Lo Espejo 2301, San Bernardo", "+56 2 2771 4455",
                    "rrhh@automotrizdelsur.cl", "Servicios automotrices");
            JefeDirecto jefeTaller = new JefeDirecto(
                    "Héctor Salas Muñoz", "Jefe de Taller",
                    "hector.salas@automotrizdelsur.cl", "+56 9 6620 3391");
            taller.agregarJefe(jefeTaller);
            taller = empresas.save(taller);

            Empresa distribuidora = new Empresa(
                    "78.880.112-2", "Distribuidora Pacífico Ltda.",
                    "Panamericana Norte 9800, Quilicura", "+56 2 2990 1234",
                    "personas@distpacifico.cl", "Logística y distribución");
            distribuidora.agregarJefe(new JefeDirecto(
                    "Marcela Araya Pizarro", "Supervisora de Bodega",
                    "marcela.araya@distpacifico.cl", "+56 9 5540 7781"));
            empresas.save(distribuidora);

            // ---- Prácticas de ejemplo ---------------------------------------
            LocalDate hoy = LocalDate.now();

            Practica practicaAna = new Practica();
            practicaAna.setEstudiante(ana);
            practicaAna.setEmpresa(constructora);
            practicaAna.setJefeDirecto(jefeConstructora);
            practicaAna.setProfesorSupervisor(supervisor);
            practicaAna.setFechaInicio(hoy.minusDays(20));
            practicaAna.setFechaTermino(hoy.plusDays(25));
            practicaAna.setDescripcionActividades(
                    "Apoyo administrativo en la oficina central: registro de facturas, "
                    + "control de asistencia del personal de obra y archivo de documentación.");
            practicaAna.setHorasComprometidas(360);
            practicaAna.setEstado(EstadoPractica.EN_CURSO);

            Practica practicaBruno = new Practica();
            practicaBruno.setEstudiante(bruno);
            practicaBruno.setEmpresa(taller);
            practicaBruno.setJefeDirecto(jefeTaller);
            practicaBruno.setProfesorSupervisor(jefeCarrera);
            practicaBruno.setFechaInicio(hoy.minusDays(95));
            practicaBruno.setFechaTermino(hoy.minusDays(40));
            practicaBruno.setDescripcionActividades(
                    "Mantención preventiva de vehículos livianos, cambio de lubricantes "
                    + "y apoyo en el diagnóstico electrónico bajo supervisión del jefe de taller.");
            practicaBruno.setHorasComprometidas(440);
            practicaBruno.setEstado(EstadoPractica.APROBADA);
            practicaBruno.setObservacionesProfesor(
                    "Desempeño destacado. El jefe directo valora su puntualidad y disposición.");

            practicas.saveAll(List.of(practicaAna, practicaBruno));
        };
    }
}
