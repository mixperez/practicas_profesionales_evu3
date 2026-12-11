package cl.ipss.practicas.service;

import cl.ipss.practicas.model.RegistroAuditoria;
import cl.ipss.practicas.repository.RegistroAuditoriaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Servicio de auditoría: deja constancia en MongoDB de cada cambio hecho sobre
 * los datos.
 *
 * El proyecto usa dos niveles de auditoría complementarios:
 *
 *  1. AUTOMÁTICA, en la base relacional. Los campos de EntidadAuditable
 *     (@CreatedBy, @CreatedDate, @LastModifiedBy, @LastModifiedDate) guardan
 *     quién creó o modificó por última vez cada fila y cuándo. Responden a la
 *     pregunta "en qué estado está este registro y quién lo dejó así".
 *
 *  2. HISTÓRICA, en MongoDB, a cargo de esta clase. Cada acción genera un
 *     documento nuevo, de modo que queda el rastro completo de la vida del
 *     registro, incluidas las eliminaciones, que en la base relacional
 *     desaparecen. Responde a la pregunta "qué pasó con este registro".
 *
 * Si MongoDB no está disponible, la operación principal NO se interrumpe: el
 * fallo se anota en el log y la aplicación sigue funcionando. Se prefiere
 * perder una línea de bitácora antes que impedir que un estudiante registre su
 * práctica.
 */
@Service
public class AuditoriaService {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaService.class);

    public static final String CREAR = "CREAR";
    public static final String ACTUALIZAR = "ACTUALIZAR";
    public static final String ELIMINAR = "ELIMINAR";

    private final RegistroAuditoriaRepository bitacoraRepository;

    public AuditoriaService(RegistroAuditoriaRepository bitacoraRepository) {
        this.bitacoraRepository = bitacoraRepository;
    }

    /**
     * Graba un movimiento en la bitácora.
     *
     * @param entidad   nombre de la entidad afectada, por ejemplo "Práctica"
     * @param idEntidad identificador del registro en la base relacional
     * @param acción    CREAR, ACTUALIZAR o ELIMINAR
     * @param detalle   resumen legible del movimiento
     * @param datos     valores del registro al momento del cambio
     */
    public void registrar(String entidad, Long idEntidad, String accion,
                          String detalle, Map<String, Object> datos) {
        try {
            RegistroAuditoria registro = new RegistroAuditoria(
                    entidad, idEntidad, accion,
                    usuarioActual(), rolActual(), detalle, datos);

            bitacoraRepository.save(registro);

        } catch (RuntimeException ex) {
            // Si MongoDB no está disponible se avisa en el log, pero no se corta
            // la operación principal que ya se guardó en la base relacional.
            log.warn("No se pudo escribir en la bitacora de auditoria ({}): {}",
                    ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    /** Últimos movimientos, para la pantalla de auditoría del profesor. */
    public List<RegistroAuditoria> ultimosMovimientos() {
        try {
            return bitacoraRepository.findTop100ByOrderByFechaHoraDesc();
        } catch (RuntimeException ex) {
            log.warn("No se pudo leer la bitacora de auditoria: {}", ex.getMessage());
            return List.of();
        }
    }

    /** Historial completo de un registro, para seguir su trazabilidad. */
    public List<RegistroAuditoria> historialDe(String entidad, Long idEntidad) {
        try {
            return bitacoraRepository.findByEntidadAndIdEntidadOrderByFechaHoraDesc(entidad, idEntidad);
        } catch (RuntimeException ex) {
            log.warn("No se pudo leer el historial de auditoria: {}", ex.getMessage());
            return List.of();
        }
    }

    /** Indica si la bitácora está operativa, para avisarlo en la pantalla. */
    public boolean bitacoraDisponible() {
        try {
            bitacoraRepository.count();
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /** Correo del usuario autenticado, tomado del contexto de seguridad. */
    private String usuarioActual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return (autenticacion != null) ? autenticacion.getName() : "sistema";
    }

    /** Rol del usuario autenticado, sin el prefijo ROLE_. */
    private String rolActual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null) {
            return "SISTEMA";
        }
        return autenticacion.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("SISTEMA");
    }
}
