package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PalabraTest {

    @Test
    void normalizaAMinusculas() {
        assertEquals("palabra", new Palabra("  PaLaBrA ").getPalabra());
    }

    @Test
    void palabraVaciaNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> new Palabra(""));
        assertThrows(IllegalArgumentException.class, () -> new Palabra(null));
    }

    @Test
    void ocurrenciasYContiene() {
        Palabra p = new Palabra("palabra");
        assertEquals(3, p.ocurrencias('a'));
        assertEquals(1, p.ocurrencias('p'));
        assertEquals(0, p.ocurrencias('z'));
        assertTrue(p.contiene('b'));
        assertFalse(p.contiene('z'));
    }

    @Test
    void mascaraYCompleta() {
        Palabra p = new Palabra("palabra");
        assertEquals("_ a _ a _ _ a", p.mascara(Set.of('a')));
        assertFalse(p.estaCompleta(Set.of('a', 'p')));
        assertTrue(p.estaCompleta(Set.of('p', 'a', 'l', 'b', 'r', 'z')));
    }

    @Test
    void registroIdaYVuelta() {
        RegistroHistorial r = new RegistroHistorial("Sara", "palabra", "Victoria", 2);
        assertEquals("Sara,palabra,Victoria,2", r.toLinea());
        assertEquals(r, RegistroHistorial.desdeLinea("Sara,palabra,Victoria,2"));
        assertThrows(IllegalArgumentException.class, () -> RegistroHistorial.desdeLinea("a,b,c"));
    }
}
