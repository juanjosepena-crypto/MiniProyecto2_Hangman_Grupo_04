package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GestorArchivosTest {

    @TempDir
    Path dir;

    private GestorArchivos gestor() {
        return new GestorArchivos(dir.resolve("palabras.txt"), dir.resolve("historial.txt"));
    }

    private void escribirPalabras(String contenido) throws IOException {
        Files.writeString(dir.resolve("palabras.txt"), contenido, StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------ palabras.txt

    @Test
    @DisplayName("palabras.txt válido: lee una palabra por línea e ignora líneas vacías")
    void leePalabras() throws Exception {
        escribirPalabras("palabra\n\n  teclado \nVENTANA\n");
        assertEquals(List.of("palabra", "teclado", "ventana"), gestor().cargarPalabras());
    }

    @Test
    @DisplayName("Archivo de una sola palabra: siempre se elige esa palabra")
    void unaSolaPalabra() throws Exception {
        escribirPalabras("palabra\n");
        GestorArchivos g = gestor();
        for (int i = 0; i < 5; i++) {
            assertEquals("palabra", g.elegirPalabraAleatoria().getPalabra());
        }
    }

    @Test
    void eleccionAleatoriaUsaElRandom() throws Exception {
        escribirPalabras("uno\ndos\ntres\n");
        GestorArchivos g = new GestorArchivos(dir.resolve("palabras.txt"), dir.resolve("historial.txt"),
                new Random(0) {
                    @Override
                    public int nextInt(int bound) {
                        return 2;
                    }
                });
        assertEquals("tres", g.elegirPalabraAleatoria().getPalabra());
    }

    @Test
    @DisplayName("palabras.txt ausente -> mensaje de error")
    void palabrasAusente() {
        ArchivoException e = assertThrows(ArchivoException.class, () -> gestor().cargarPalabras());
        assertTrue(e.getMessage().contains("No se encontró"));
    }

    @Test
    @DisplayName("palabras.txt vacío (o solo líneas en blanco) -> mensaje de error")
    void palabrasVacio() throws Exception {
        escribirPalabras("\n   \n");
        ArchivoException e = assertThrows(ArchivoException.class, () -> gestor().cargarPalabras());
        assertTrue(e.getMessage().contains("vacío"));
    }

    @Test
    @DisplayName("palabras.txt inaccesible (es un directorio) -> mensaje de error")
    void palabrasInaccesible() throws Exception {
        Files.createDirectory(dir.resolve("palabras.txt"));
        ArchivoException e = assertThrows(ArchivoException.class, () -> gestor().cargarPalabras());
        assertTrue(e.getMessage().contains("No se pudo leer"));
    }

    @Test
    @DisplayName("Se puede reintentar: tras corregir el archivo, la carga funciona")
    void reintentar() throws Exception {
        GestorArchivos g = gestor();
        assertThrows(ArchivoException.class, g::cargarPalabras);
        escribirPalabras("palabra\n");
        assertEquals(List.of("palabra"), g.cargarPalabras());
    }

    // ------------------------------------------------------------ historial.txt

    @Test
    @DisplayName("Historial antes de que exista: no hay partidas guardadas")
    void historialInexistente() throws Exception {
        GestorArchivos g = gestor();
        assertFalse(g.existeHistorial());
        assertTrue(g.leerHistorial().isEmpty());
    }

    @Test
    @DisplayName("Dos partidas: una línea por partida y se conserva la primera")
    void dosPartidasConservaAnteriores() throws Exception {
        Path historial = dir.resolve("historial.txt");
        Files.writeString(historial, "Ana,teclado,Derrota,6\n", StandardCharsets.UTF_8);

        GestorArchivos g = gestor();
        g.guardarPartida(new RegistroHistorial("Sara", "palabra", "Victoria", 2));
        g.guardarPartida(new RegistroHistorial("Luis", "ventana", "Derrota", 6));

        assertEquals(List.of("Ana,teclado,Derrota,6", "Sara,palabra,Victoria,2", "Luis,ventana,Derrota,6"),
                Files.readAllLines(historial));

        List<RegistroHistorial> registros = g.leerHistorial();
        assertEquals(3, registros.size());
        assertEquals(new RegistroHistorial("Sara", "palabra", "Victoria", 2), registros.get(1));
    }

    @Test
    @DisplayName("Leer el historial varias veces no lo modifica")
    void leerNoDuplica() throws Exception {
        GestorArchivos g = gestor();
        g.guardarPartida(new RegistroHistorial("Sara", "palabra", "Victoria", 2));
        assertEquals(1, g.leerHistorial().size());
        assertEquals(1, g.leerHistorial().size());
    }

    @Test
    @DisplayName("Partida completa: el registro se guarda una sola vez")
    void partidaCompletaSeGuardaUnaVez() throws Exception {
        GestorArchivos g = gestor();
        Partida p = new Partida("Sara", new Palabra("ab"));
        for (String tecla : new String[]{"a", "z", "b", "c", "a", "b"}) {
            // misma condición que usa el controlador para guardar
            if (p.intentarLetra(tecla).terminoPartida()) {
                g.guardarPartida(p.toRegistro());
            }
        }
        assertEquals(List.of("Sara,ab,Victoria,1"), Files.readAllLines(dir.resolve("historial.txt")));
    }

    @Test
    @DisplayName("Fallo al escribir historial -> excepción con mensaje; la partida conserva su resultado")
    void falloAlGuardar() throws Exception {
        Files.createDirectory(dir.resolve("historial.txt")); // no se puede abrir como archivo
        Partida p = new Partida("Sara", new Palabra("a"));
        p.intentarLetra("a");

        ArchivoException e = assertThrows(ArchivoException.class, () -> gestor().guardarPartida(p.toRegistro()));
        assertTrue(e.getMessage().contains("No se pudo guardar"));
        assertEquals(Partida.Estado.VICTORIA, p.getEstado());
    }

    @Test
    void lineasCorruptasSeOmiten() throws Exception {
        Files.writeString(dir.resolve("historial.txt"), "Sara,palabra,Victoria,2\nbasura\n\nAna,x,Derrota,seis\n");
        assertEquals(1, gestor().leerHistorial().size());
    }
}
