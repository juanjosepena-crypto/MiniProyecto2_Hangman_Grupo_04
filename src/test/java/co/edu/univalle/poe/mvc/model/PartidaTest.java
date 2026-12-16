package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    private Partida nueva(String palabra) {
        return new Partida("Sara", new Palabra(palabra));
    }

    // ---------------------------------------------------------------- nombre

    @Test
    @DisplayName("Nombre vacío o solo espacios no permite iniciar")
    void nombreVacio() {
        assertThrows(IllegalArgumentException.class, () -> Partida.validarNombre(""));
        assertThrows(IllegalArgumentException.class, () -> Partida.validarNombre("   "));
        assertThrows(IllegalArgumentException.class, () -> Partida.validarNombre(null));
    }

    @Test
    @DisplayName("Nombre con coma no permite iniciar")
    void nombreConComa() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Partida.validarNombre("Sara,Ana"));
        assertTrue(e.getMessage().contains("coma"));
    }

    @Test
    void nombreValidoSeRecorta() {
        assertEquals("Sara", Partida.validarNombre("  Sara "));
    }

    // ---------------------------------------------------------------- inicio

    @Test
    @DisplayName("Al iniciar: una casilla vacía por letra y 6 intentos")
    void estadoInicial() {
        Partida p = nueva("palabra");
        assertEquals(7, p.getPalabra().getLongitud());
        assertEquals("_ _ _ _ _ _ _", p.getMascara());
        assertEquals(6, p.getIntentosRestantes());
        assertEquals(0, p.getErrores());
        assertTrue(p.getLetrasProbadas().isEmpty());
        assertEquals(Partida.Estado.EN_CURSO, p.getEstado());
    }

    // ---------------------------------------------------------------- jugadas

    @Test
    @DisplayName("Letra repetida en la palabra revela todas sus posiciones")
    void revelaTodasLasPosiciones() {
        Partida p = nueva("palabra");
        ResultadoJugada r = p.intentarLetra("a");
        assertEquals(ResultadoJugada.Tipo.ACIERTO, r.tipo());
        assertEquals(3, r.ocurrencias());
        assertEquals("_ a _ a _ _ a", p.getMascara());
        assertTrue(p.estaDescubierta(1));
        assertTrue(p.estaDescubierta(3));
        assertTrue(p.estaDescubierta(6));
        assertFalse(p.estaDescubierta(0));
        assertEquals(6, p.getIntentosRestantes());
    }

    @Test
    void mayusculaSeTrataComoMinuscula() {
        Partida p = nueva("palabra");
        assertEquals(ResultadoJugada.Tipo.ACIERTO, p.intentarLetra("A").tipo());
        assertEquals("_ a _ a _ _ a", p.getMascara());
    }

    @Test
    @DisplayName("Letra incorrecta por primera vez descuenta un intento")
    void falloDescuentaIntento() {
        Partida p = nueva("palabra");
        ResultadoJugada r = p.intentarLetra("z");
        assertEquals(ResultadoJugada.Tipo.FALLO, r.tipo());
        assertEquals(5, p.getIntentosRestantes());
        assertEquals(1, p.getErrores());
    }

    @Test
    @DisplayName("Letra incorrecta repetida no descuenta intentos")
    void falloRepetidoNoDescuenta() {
        Partida p = nueva("palabra");
        p.intentarLetra("z");
        ResultadoJugada r = p.intentarLetra("z");
        assertEquals(ResultadoJugada.Tipo.REPETIDA, r.tipo());
        assertEquals(5, p.getIntentosRestantes());
    }

    @Test
    @DisplayName("Letra correcta repetida no cambia intentos")
    void aciertoRepetido() {
        Partida p = nueva("palabra");
        p.intentarLetra("a");
        assertEquals(ResultadoJugada.Tipo.REPETIDA, p.intentarLetra("A").tipo());
        assertEquals(6, p.getIntentosRestantes());
    }

    @Test
    @DisplayName("Datos inválidos no cambian intentos ni letras probadas")
    void datoInvalido() {
        Partida p = nueva("palabra");
        for (String dato : new String[]{"1", "#", " ", "á", "\r", "\b", "", "ab", null}) {
            assertEquals(ResultadoJugada.Tipo.INVALIDA, p.intentarLetra(dato).tipo(), "dato: " + dato);
        }
        assertEquals(6, p.getIntentosRestantes());
        assertTrue(p.getLetrasProbadas().isEmpty());
    }

    @Test
    void enieEsLetraValida() {
        Partida p = nueva("niño");
        assertEquals(ResultadoJugada.Tipo.ACIERTO, p.intentarLetra("ñ").tipo());
        assertEquals("_ _ ñ _", p.getMascara());
    }

    // ---------------------------------------------------------------- cierre

    @Test
    @DisplayName("Victoria al revelar toda la palabra; termina solo en la última jugada")
    void victoria() {
        Partida p = nueva("palabra");
        p.intentarLetra("x"); // 1 error
        assertFalse(p.intentarLetra("p").terminoPartida());
        assertFalse(p.intentarLetra("a").terminoPartida());
        assertFalse(p.intentarLetra("l").terminoPartida());
        assertFalse(p.intentarLetra("b").terminoPartida());
        ResultadoJugada ultima = p.intentarLetra("r");
        assertTrue(ultima.terminoPartida());
        assertEquals(Partida.Estado.VICTORIA, p.getEstado());
        assertEquals(new RegistroHistorial("Sara", "palabra", "Victoria", 1), p.toRegistro());
    }

    @Test
    @DisplayName("Derrota al sexto error")
    void derrota() {
        Partida p = nueva("palabra");
        String[] fallos = {"c", "d", "e", "f", "g"};
        for (String f : fallos) {
            assertFalse(p.intentarLetra(f).terminoPartida());
        }
        assertEquals(1, p.getIntentosRestantes());
        ResultadoJugada sexto = p.intentarLetra("h");
        assertTrue(sexto.terminoPartida());
        assertEquals(Partida.Estado.DERROTA, p.getEstado());
        assertEquals(0, p.getIntentosRestantes());
        assertEquals("Sara,palabra,Derrota,6", p.toRegistro().toLinea());
    }

    @Test
    @DisplayName("Tras el resultado, otras teclas no cambian la partida ni vuelven a terminarla")
    void noProcesaTrasTerminar() {
        Partida p = nueva("ab");
        p.intentarLetra("a");
        assertTrue(p.intentarLetra("b").terminoPartida());

        String mascara = p.getMascara();
        int errores = p.getErrores();
        for (String tecla : new String[]{"z", "a", "1"}) {
            ResultadoJugada r = p.intentarLetra(tecla);
            assertEquals(ResultadoJugada.Tipo.PARTIDA_TERMINADA, r.tipo());
            assertFalse(r.terminoPartida(), "no debe volver a disparar el guardado");
        }
        assertEquals(mascara, p.getMascara());
        assertEquals(errores, p.getErrores());
        assertEquals(Partida.Estado.VICTORIA, p.getEstado());
    }

    @Test
    void registroAntesDeTerminarFalla() {
        assertThrows(IllegalStateException.class, () -> nueva("palabra").toRegistro());
    }

    @Test
    @DisplayName("Una partida nueva reinicia casillas, letras probadas e intentos")
    void nuevaPartidaReinicia() {
        Partida p1 = nueva("palabra");
        p1.intentarLetra("a");
        p1.intentarLetra("z");
        Partida p2 = nueva("palabra");
        assertEquals("_ _ _ _ _ _ _", p2.getMascara());
        assertTrue(p2.getLetrasProbadas().isEmpty());
        assertEquals(6, p2.getIntentosRestantes());
    }
}
