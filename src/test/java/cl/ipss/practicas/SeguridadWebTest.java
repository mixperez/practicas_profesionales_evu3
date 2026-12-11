package cl.ipss.practicas;

import cl.ipss.practicas.model.Empresa;
import cl.ipss.practicas.model.Estudiante;
import cl.ipss.practicas.model.JefeDirecto;
import cl.ipss.practicas.model.Profesor;
import cl.ipss.practicas.repository.EmpresaRepository;
import cl.ipss.practicas.repository.EstudianteRepository;
import cl.ipss.practicas.repository.JefeDirectoRepository;
import cl.ipss.practicas.repository.PersonaRepository;
import cl.ipss.practicas.repository.PracticaRepository;
import cl.ipss.practicas.repository.ProfesorRepository;
import cl.ipss.practicas.seguridad.UsuarioSistema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Pruebas de la capa web y del control de acceso por perfil.
 *
 * Comprueban que las restricciones no dependan solo de ocultar botones: aunque
 * un estudiante escriba la dirección a mano, el servidor debe rechazar las
 * operaciones reservadas al profesor.
 *
 * MockMvc simula peticiones HTTP sin levantar un servidor real. El
 * postprocesador user(...) inyecta un UsuarioSistema como usuario autenticado,
 * que es el mismo tipo que usa la aplicación en producción.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadWebTest {

    @Autowired private MockMvc mvc;
    @Autowired private PracticaRepository practicaRepository;
    @Autowired private EmpresaRepository empresaRepository;
    @Autowired private JefeDirectoRepository jefeRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private ProfesorRepository profesorRepository;
    @Autowired private PersonaRepository personaRepository;

    private UsuarioSistema comoEstudiante;
    private UsuarioSistema comoProfesor;
    private Long empresaId;
    private Long jefeId;
    private Long profesorId;

    @BeforeEach
    void prepararDatos() {
        practicaRepository.deleteAll();
        empresaRepository.deleteAll();
        personaRepository.deleteAll();

        Estudiante estudiante = estudianteRepository.save(new Estudiante(
                "11.111.111-1", "Ana", "Montero", "ana.web@colegio.cl",
                "+56 9 1111 1111", "clave", "Administracion", 2026, "Calle 1"));

        Profesor profesor = profesorRepository.save(new Profesor(
                "12.345.678-5", "Carmen", "Riquelme", "carmen.web@colegio.cl",
                "+56 9 2222 2222", "clave", "Administracion", "Coordinadora"));

        Empresa e = new Empresa("76.543.210-3", "Constructora Andes",
                "Av. Siempre Viva 742", "+56 2 2345 6789", "contacto@andes.cl", "Construccion");
        e.agregarJefe(new JefeDirecto("Patricia Núñez", "Jefa",
                "patricia@andes.cl", "+56 9 3333 3333"));
        Empresa guardada = empresaRepository.save(e);

        empresaId = guardada.getId();
        jefeId = jefeRepository.findByEmpresaIdOrderByNombreAsc(empresaId).get(0).getId();
        profesorId = profesor.getId();

        comoEstudiante = new UsuarioSistema(estudiante);
        comoProfesor = new UsuarioSistema(profesor);
    }

    // ---------------------------------------------------------------
    // Acceso sin sesión
    // ---------------------------------------------------------------

    @Test
    @DisplayName("Sin iniciar sesión, el sistema redirige a la pantalla de ingreso")
    void sinSesionRedirigeAlLogin() throws Exception {
        mvc.perform(get("/practicas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("La pantalla de ingreso es pública")
    void elLoginEsPublico() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    // ---------------------------------------------------------------
    // Perfil estudiante: puede agregar y leer
    // ---------------------------------------------------------------

    @Test
    @DisplayName("El estudiante ve su listado de prácticas")
    void elEstudianteVeSuListado() throws Exception {
        mvc.perform(get("/practicas").with(user(comoEstudiante)))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/listado"))
                .andExpect(content().string(containsString("Mis prácticas")));
    }

    @Test
    @DisplayName("El estudiante puede registrar una práctica a su nombre")
    void elEstudianteRegistraUnaPractica() throws Exception {
        mvc.perform(post("/practicas").with(user(comoEstudiante)).with(csrf())
                        .param("empresaId", empresaId.toString())
                        .param("jefeDirectoId", jefeId.toString())
                        .param("profesorId", profesorId.toString())
                        .param("fechaInicio", java.time.LocalDate.now().plusDays(10).toString())
                        .param("fechaTermino", java.time.LocalDate.now().plusDays(70).toString())
                        .param("horasComprometidas", "360")
                        .param("descripcionActividades",
                                "Apoyo administrativo en la oficina central de la empresa."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/practicas/*"));
    }

    @Test
    @DisplayName("Un formulario incompleto vuelve a la vista con los errores")
    void formularioIncompletoMuestraErrores() throws Exception {
        mvc.perform(post("/practicas").with(user(comoEstudiante)).with(csrf())
                        .param("empresaId", "")
                        .param("descripcionActividades", "corto"))
                .andExpect(status().isOk())
                .andExpect(view().name("practicas/formulario"));
    }

    // ---------------------------------------------------------------
    // Perfil estudiante: NO puede actualizar ni eliminar
    // ---------------------------------------------------------------

    @Test
    @DisplayName("El estudiante no puede abrir el formulario de edición")
    void elEstudianteNoPuedeEditar() throws Exception {
        mvc.perform(get("/practicas/1/editar").with(user(comoEstudiante)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("El estudiante no puede eliminar una práctica")
    void elEstudianteNoPuedeEliminar() throws Exception {
        mvc.perform(post("/practicas/1/eliminar").with(user(comoEstudiante)).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("El estudiante no puede entrar a la auditoría ni a las empresas")
    void elEstudianteNoAccedeAlasSeccionesDelProfesor() throws Exception {
        mvc.perform(get("/auditoria").with(user(comoEstudiante)))
                .andExpect(status().isForbidden());

        mvc.perform(get("/empresas").with(user(comoEstudiante)))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------
    // Perfil profesor: acceso completo
    // ---------------------------------------------------------------

    @Test
    @DisplayName("El profesor ve todas las prácticas con el resumen por estado")
    void elProfesorVeTodasLasPracticas() throws Exception {
        mvc.perform(get("/practicas").with(user(comoProfesor)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Todas las prácticas")));
    }

    @Test
    @DisplayName("El profesor entra a la bitácora de auditoría y al catálogo de empresas")
    void elProfesorAccedeASusSecciones() throws Exception {
        mvc.perform(get("/auditoria").with(user(comoProfesor)))
                .andExpect(status().isOk())
                .andExpect(view().name("auditoria/bitacora"));

        mvc.perform(get("/empresas").with(user(comoProfesor)))
                .andExpect(status().isOk())
                .andExpect(view().name("empresas/listado"));
    }

    @Test
    @DisplayName("El profesor registra una empresa nueva")
    void elProfesorRegistraUnaEmpresa() throws Exception {
        mvc.perform(post("/empresas").with(user(comoProfesor)).with(csrf())
                        .param("nombre", "Distribuidora Pacífico")
                        .param("rut", "77.112.398-8")
                        .param("direccion", "Panamericana Norte 9800")
                        .param("telefono", "+56 2 2990 1234")
                        .param("email", "personas@pacifico.cl")
                        .param("rubro", "Logistica"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("Una empresa con RUT inválido no se guarda")
    void rechazaEmpresaConRutInvalido() throws Exception {
        mvc.perform(post("/empresas").with(user(comoProfesor)).with(csrf())
                        .param("nombre", "Empresa Falsa")
                        .param("rut", "11.111.111-9")
                        .param("direccion", "Calle 1")
                        .param("telefono", "+56 2 1111 1111")
                        .param("email", "falsa@falsa.cl")
                        .param("rubro", "Otro"))
                .andExpect(status().isOk())
                .andExpect(view().name("empresas/formulario"));
    }
}
