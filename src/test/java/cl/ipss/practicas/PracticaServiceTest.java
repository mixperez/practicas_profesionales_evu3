package cl.ipss.practicas;

import cl.ipss.practicas.dto.PracticaForm;
import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.EstadoPractica;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.Practica;
import cl.ipss.practicas.model.Profesor;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PersonaRepository;
import cl.ipss.practicas.repository.PracticaRepository;
import cl.ipss.practicas.repository.ProfesorRepository;
import cl.ipss.practicas.service.PracticaService;
import cl.ipss.practicas.service.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de las reglas de negocio de las prácticas.
 *
 * @SpringBootTest levanta la aplicación completa con la base H2 del perfil
 * "test", de modo que se comprueba el comportamiento real del servicio junto a
 * los repositorios, la herencia JPA y las transacciones.
 */
@SpringBootTest
@ActiveProfiles("test")
class PracticaServiceTest {

    @Autowired private PracticaService practicaService;
    @Autowired private PracticaRepository practicaRepository;
    @Autowired private EmpresaRepository empresaRepository;
    @Autowired private JefeDirectoRepository jefeRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private ProfesorRepository profesorRepository;
    @Autowired private PersonaRepository personaRepository;

    private Estudiante estudiante;
    private Profesor profesor;
    private Empresa empresa;
    private JefeDirecto jefe;
    private Empresa otraEmpresa;
    private JefeDirecto jefeDeOtraEmpresa;

    /**
     * Antes de cada prueba se limpia la base y se crean los datos mínimos.
     * El orden del borrado respeta las claves foráneas: primero las prácticas,
     * que apuntan a todo lo demás, luego las empresas (que arrastran a sus
     * jefes) y por último las personas.
     */
    @BeforeEach
    void prepararDatos() {
        practicaRepository.deleteAll();
        empresaRepository.deleteAll();
        personaRepository.deleteAll();

        estudiante = estudianteRepository.save(new Estudiante(
                "11.111.111-1", "Ana", "Montero", "ana.test@colegio.cl",
                "+56 9 1111 1111", "clave", "Técnico en Administración", 2026,
                "Calle Falsa 123"));

        profesor = profesorRepository.save(new Profesor(
                "12.345.678-5", "Carmen", "Riquelme", "carmen.test@colegio.cl",
                "+56 9 2222 2222", "clave", "Administracion", "Coordinadora"));

        Empresa e = new Empresa("76.543.210-3", "Constructora Andes",
                "Av. Siempre Viva 742", "+56 2 2345 6789", "contacto@andes.cl", "Construccion");
        jefe = new JefeDirecto("Patricia Núñez", "Jefa de Administración",
                "patricia@andes.cl", "+56 9 3333 3333");
        e.agregarJefe(jefe);
        empresa = empresaRepository.save(e);
        jefe = jefeRepository.findByEmpresaIdOrderByNombreAsc(empresa.getId()).get(0);

        Empresa otra = new Empresa("22.222.222-2", "Automotriz del Sur",
                "Camino Largo 100", "+56 2 2771 4455", "rrhh@sur.cl", "Automotriz");
        jefeDeOtraEmpresa = new JefeDirecto("Héctor Salas", "Jefe de Taller",
                "hector@sur.cl", "+56 9 4444 4444");
        otra.agregarJefe(jefeDeOtraEmpresa);
        otraEmpresa = empresaRepository.save(otra);
        jefeDeOtraEmpresa = jefeRepository.findByEmpresaIdOrderByNombreAsc(otraEmpresa.getId()).get(0);
    }

    /** Formulario válido de apoyo, para no repetirlo en cada prueba. */
    private PracticaForm formulario(LocalDate inicio, LocalDate termino) {
        PracticaForm form = new PracticaForm();
        form.setEmpresaId(empresa.getId());
        form.setJefeDirectoId(jefe.getId());
        form.setProfesorId(profesor.getId());
        form.setFechaInicio(inicio);
        form.setFechaTermino(termino);
        form.setHorasComprometidas(360);
        form.setDescripcionActividades(
                "Apoyo administrativo en la oficina central de la empresa.");
        return form;
    }

    // ---------------------------------------------------------------
    // Herencia
    // ---------------------------------------------------------------

    @Test
    @DisplayName("La herencia asigna a cada persona el rol que le corresponde")
    void laHerenciaAsignaElRol() {
        assertEquals("ESTUDIANTE", estudiante.getRol());
        assertEquals("PROFESOR", profesor.getRol());

        // El repositorio de la clase padre devuelve ambos tipos ya instanciados
        assertEquals(2, personaRepository.count());
        assertTrue(personaRepository.findByEmailIgnoreCase("ana.test@colegio.cl").isPresent());
    }

    // ---------------------------------------------------------------
    // CREAR
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Se registra una práctica valida y queda asociada al estudiante")
    void seRegistraUnaPracticaValida() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        Practica practica = practicaService.crear(formulario(inicio, inicio.plusDays(60)),
                estudiante.getId());

        assertEquals(estudiante.getId(), practica.getEstudiante().getId());
        assertEquals(EstadoPractica.PENDIENTE, practica.getEstado());

        List<Practica> suyas = practicaService.listarDeEstudiante(estudiante.getId());
        assertEquals(1, suyas.size());
    }

    @Test
    @DisplayName("La auditoría automática registra quién creó el registro")
    void laAuditoriaAutomaticaRegistraElAutor() {
        LocalDate inicio = LocalDate.now().plusDays(5);
        Practica practica = practicaService.crear(formulario(inicio, inicio.plusDays(45)),
                estudiante.getId());

        // Sin sesión iniciada, AuditorAwareImpl registra "sistema"
        assertEquals("sistema", practica.getCreadoPor());
        assertTrue(practica.getCreadoEn() != null);
    }

    // ---------------------------------------------------------------
    // Validaciones de negocio
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Rechaza una práctica cuya fecha de término es anterior al inicio")
    void rechazaFechasInvertidas() {
        LocalDate inicio = LocalDate.now().plusDays(30);

        assertThrows(ReglaNegocioException.class,
                () -> practicaService.crear(formulario(inicio, inicio.minusDays(5)),
                        estudiante.getId()));
    }

    @Test
    @DisplayName("Rechaza una práctica más corta que la duración mínima exigida")
    void rechazaPracticaDemasiadoCorta() {
        LocalDate inicio = LocalDate.now().plusDays(10);

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> practicaService.crear(formulario(inicio, inicio.plusDays(5)),
                        estudiante.getId()));

        assertTrue(error.getMessage().toLowerCase().contains("días"));
    }

    @Test
    @DisplayName("Rechaza dos prácticas del mismo estudiante en fechas que se cruzan")
    void rechazaPracticasSolapadas() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        practicaService.crear(formulario(inicio, inicio.plusDays(60)), estudiante.getId());

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> practicaService.crear(formulario(inicio.plusDays(20), inicio.plusDays(80)),
                        estudiante.getId()));

        assertTrue(error.getMessage().toLowerCase().contains("fechas"));
    }

    @Test
    @DisplayName("Rechaza un jefe directo que no pertenece a la empresa elegida")
    void rechazaJefeDeOtraEmpresa() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        PracticaForm form = formulario(inicio, inicio.plusDays(60));
        form.setJefeDirectoId(jefeDeOtraEmpresa.getId());

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> practicaService.crear(form, estudiante.getId()));

        assertTrue(error.getMessage().contains("no pertenece"));
    }

    // ---------------------------------------------------------------
    // ACTUALIZAR y ELIMINAR
    // ---------------------------------------------------------------

    @Test
    @DisplayName("El profesor actualiza el estado y las observaciones de la práctica")
    void seActualizaLaPractica() {
        LocalDate inicio = LocalDate.now().minusDays(80);
        Practica practica = practicaService.crear(formulario(inicio, inicio.plusDays(60)),
                estudiante.getId());

        PracticaForm cambios = formulario(inicio, inicio.plusDays(60));
        cambios.setEstado(EstadoPractica.APROBADA.name());
        cambios.setObservacionesProfesor("Desempeño destacado durante toda la práctica.");
        cambios.setHorasComprometidas(420);

        Practica actualizada = practicaService.actualizar(practica.getId(), cambios);

        assertEquals(EstadoPractica.APROBADA, actualizada.getEstado());
        assertEquals(420, actualizada.getHorasComprometidas());
        assertTrue(actualizada.getObservacionesProfesor().contains("destacado"));
    }

    @Test
    @DisplayName("Al editar, la propia práctica no cuenta como solapamiento")
    void alEditarNoSeSolapaConsigoMisma() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        Practica practica = practicaService.crear(formulario(inicio, inicio.plusDays(60)),
                estudiante.getId());

        PracticaForm cambios = formulario(inicio, inicio.plusDays(70));
        Practica actualizada = practicaService.actualizar(practica.getId(), cambios);

        assertEquals(inicio.plusDays(70), actualizada.getFechaTermino());
    }

    @Test
    @DisplayName("El profesor elimina una práctica y desaparece del listado")
    void seEliminaLaPractica() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        Practica practica = practicaService.crear(formulario(inicio, inicio.plusDays(60)),
                estudiante.getId());

        practicaService.eliminar(practica.getId());

        assertTrue(practicaService.listarDeEstudiante(estudiante.getId()).isEmpty());
        assertThrows(ReglaNegocioException.class, () -> practicaService.obtener(practica.getId()));
    }

    // ---------------------------------------------------------------
    // LEER
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Un estudiante no puede abrir la práctica de otro")
    void unEstudianteNoAccedeALaPracticaDeOtro() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        Practica practica = practicaService.crear(formulario(inicio, inicio.plusDays(60)),
                estudiante.getId());

        Estudiante otro = estudianteRepository.save(new Estudiante(
                "20.000.003-K", "Bruno", "Cardenas", "bruno.test@colegio.cl",
                "+56 9 5555 5555", "clave", "Mecanica", 2026, "Otra calle 1"));

        assertThrows(ReglaNegocioException.class,
                () -> practicaService.obtenerDeEstudiante(practica.getId(), otro.getId()));
    }

    @Test
    @DisplayName("El filtro del profesor encuentra la práctica por el nombre de la empresa")
    void elFiltroEncuentraPorEmpresa() {
        LocalDate inicio = LocalDate.now().plusDays(10);
        practicaService.crear(formulario(inicio, inicio.plusDays(60)), estudiante.getId());

        assertEquals(1, practicaService.listarParaProfesor(null, "Andes").size());
        assertEquals(0, practicaService.listarParaProfesor(null, "Inexistente").size());
        assertEquals(1, practicaService.listarParaProfesor(EstadoPractica.PENDIENTE, "").size());
        assertEquals(0, practicaService.listarParaProfesor(EstadoPractica.APROBADA, "").size());
    }
}
