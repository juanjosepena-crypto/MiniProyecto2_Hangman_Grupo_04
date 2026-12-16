package co.edu.univalle.poe.mvc.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lectura de palabras.txt y lectura/escritura de historial.txt.
 * Las rutas se reciben por constructor para poder probarlo con archivos temporales.
 */
public class GestorArchivos {
    public static final Path RUTA_PALABRAS = Path.of("palabras.txt");
    public static final Path RUTA_HISTORIAL = Path.of("historial.txt");

    private final Path rutaPalabras;
    private final Path rutaHistorial;
    private final Random random;

    public GestorArchivos() {
        this(RUTA_PALABRAS, RUTA_HISTORIAL, new Random());
    }

    public GestorArchivos(Path rutaPalabras, Path rutaHistorial) {
        this(rutaPalabras, rutaHistorial, new Random());
    }

    public GestorArchivos(Path rutaPalabras, Path rutaHistorial, Random random) {
        this.rutaPalabras = rutaPalabras;
        this.rutaHistorial = rutaHistorial;
        this.random = random;
    }

    /**
     * Lee palabras.txt (una palabra por línea). Se llama al iniciar cada partida.
     *
     * @throws ArchivoException si el archivo falta, no se puede leer o no tiene palabras
     */
    public List<String> cargarPalabras() throws ArchivoException {
        if (!Files.exists(rutaPalabras)) {
            throw new ArchivoException("No se encontró el archivo " + rutaPalabras.getFileName() + ".");
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(rutaPalabras, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer el archivo " + rutaPalabras.getFileName() + ".", e);
        }
        List<String> palabras = new ArrayList<>();
        for (String linea : lineas) {
            String palabra = linea.trim().toLowerCase();
            if (!palabra.isEmpty()) {
                palabras.add(palabra);
            }
        }
        if (palabras.isEmpty()) {
            throw new ArchivoException("El archivo " + rutaPalabras.getFileName() + " está vacío.");
        }
        return palabras;
    }

    /** Lee palabras.txt y devuelve una palabra elegida al azar. */
    public Palabra elegirPalabraAleatoria() throws ArchivoException {
        List<String> palabras = cargarPalabras();
        return new Palabra(palabras.get(random.nextInt(palabras.size())));
    }

    /**
     * Agrega UNA línea al final de historial.txt. Se abre en modo APPEND, así
     * que las líneas anteriores se conservan; si el archivo no existe se crea.
     */
    public void guardarPartida(RegistroHistorial registro) throws ArchivoException {
        try (BufferedWriter writer = Files.newBufferedWriter(rutaHistorial, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
            writer.write(registro.toLinea());
            writer.newLine();
        } catch (IOException e) {
            throw new ArchivoException("No se pudo guardar el historial: " + e.getMessage(), e);
        }
    }

    /** true si historial.txt existe. */
    public boolean existeHistorial() {
        return Files.exists(rutaHistorial);
    }

    /**
     * Lee historial.txt. Devuelve lista vacía si el archivo aún no existe.
     * Las líneas en blanco o mal formadas se omiten.
     */
    public List<RegistroHistorial> leerHistorial() throws ArchivoException {
        if (!existeHistorial()) {
            return List.of();
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(rutaHistorial, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArchivoException("No se pudo leer el historial: " + e.getMessage(), e);
        }
        List<RegistroHistorial> registros = new ArrayList<>();
        for (String linea : lineas) {
            if (linea.isBlank()) {
                continue;
            }
            try {
                registros.add(RegistroHistorial.desdeLinea(linea));
            } catch (IllegalArgumentException ignorada) {
                // línea corrupta: se omite para no impedir ver el resto
            }
        }
        return registros;
    }
}
