package cl.ipss.practicas;

import cl.ipss.practicas.validacion.RutValidador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la validación personalizada del RUT.
 *
 * Son pruebas unitarias puras: no levantan la aplicación, porque la clase que
 * se prueba no depende de Spring. Por eso se ejecutan en milisegundos.
 */
class RutValidadorTest {

    private RutValidador validador;

    @BeforeEach
    void preparar() {
        validador = new RutValidador();
    }

    @Test
    @DisplayName("Acepta RUT válidos, con y sin puntos")
    void aceptaRutValidos() {
        assertTrue(validador.isValid("11.111.111-1", null));
        assertTrue(validador.isValid("11111111-1", null));
        assertTrue(validador.isValid("12.345.678-5", null));
        assertTrue(validador.isValid("76.543.210-3", null));
    }

    @Test
    @DisplayName("Acepta el dígito verificador K, en mayuscula o minuscula")
    void aceptaDigitoK() {
        // 20.000.003 tiene dígito verificador K
        assertTrue(validador.isValid("20.000.003-K", null));
        assertTrue(validador.isValid("20.000.003-k", null));
    }

    @Test
    @DisplayName("Rechaza un RUT con el dígito verificador equivocado")
    void rechazaDigitoIncorrecto() {
        assertFalse(validador.isValid("11.111.111-2", null));
        assertFalse(validador.isValid("12.345.678-9", null));
    }

    @Test
    @DisplayName("Rechaza textos que no son un RUT")
    void rechazaTextosInvalidos() {
        assertFalse(validador.isValid("no-es-un-rut", null));
        assertFalse(validador.isValid("1", null));
    }

    @Test
    @DisplayName("Un valor vacio no se considera invalido: de eso se encarga @NotBlank")
    void valorVacioNoEsInvalido() {
        assertTrue(validador.isValid(null, null));
        assertTrue(validador.isValid("   ", null));
    }
}
