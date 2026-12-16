package co.edu.univalle.poe.mvc.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Estado y reglas de una partida de ahorcado.
 * <ul>
 *   <li>La palabra se representa con {@link Palabra}.</li>
 *   <li>Las letras probadas se guardan en un {@code Set<Character>} (aciertos y fallos).</li>
 *   <li>Los intentos restantes se calculan como {@code MAX_ERRORES - errores}.</li>
 * </ul>
 */
public class Partida {
    public static final int MAX_ERRORES = 6;

    public enum Estado { EN_CURSO, VICTORIA, DERROTA }

    private final String jugador;
    private final Palabra palabra;
    private final Set<Character> letrasProbadas = new LinkedHashSet<>();
    private int errores;
    private Estado estado = Estado.EN_CURSO;

    public Partida(String jugador, Palabra palabra) {
        this.jugador = validarNombre(jugador);
        if (palabra == null) {
            throw new IllegalArgumentException("La partida necesita una palabra secreta.");
        }
        this.palabra = palabra;
    }

    /**
     * Valida el nombre del jugador: debe tener contenido y no incluir comas
     * (la coma es el separador de historial.txt).
     *
     * @return el nombre sin espacios al inicio ni al final
     * @throws IllegalArgumentException con el motivo, si el nombre no es válido
     */
    public static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Escribe el nombre del jugador para iniciar.");
        }
        if (nombre.contains(",")) {
            throw new IllegalArgumentException("El nombre no puede contener comas.");
        }
        return nombre.trim();
    }

    /** Letras aceptadas: a-z y ñ, sin tildes (igual que palabras.txt). */
    public static boolean esLetraValida(char c) {
        return (c >= 'a' && c <= 'z') || c == 'ñ';
    }

    /**
     * Procesa lo que el jugador tecleó.
     *
     * @param entrada texto recibido del evento de teclado (normalmente un carácter)
     */
    public ResultadoJugada intentarLetra(String entrada) {
        if (estado != Estado.EN_CURSO) {
            return new ResultadoJugada(ResultadoJugada.Tipo.PARTIDA_TERMINADA, entrada, 0, false);
        }
        if (entrada == null || entrada.length() != 1
                || !esLetraValida(Character.toLowerCase(entrada.charAt(0)))) {
            return new ResultadoJugada(ResultadoJugada.Tipo.INVALIDA, entrada, 0, false);
        }

        char letra = Character.toLowerCase(entrada.charAt(0));
        String letraTexto = String.valueOf(letra);

        if (letrasProbadas.contains(letra)) {
            return new ResultadoJugada(ResultadoJugada.Tipo.REPETIDA, letraTexto, 0, false);
        }
        letrasProbadas.add(letra);

        if (palabra.contiene(letra)) {
            if (palabra.estaCompleta(letrasProbadas)) {
                estado = Estado.VICTORIA;
            }
            return new ResultadoJugada(ResultadoJugada.Tipo.ACIERTO, letraTexto,
                    palabra.ocurrencias(letra), estado != Estado.EN_CURSO);
        }

        errores++;
        if (errores >= MAX_ERRORES) {
            estado = Estado.DERROTA;
        }
        return new ResultadoJugada(ResultadoJugada.Tipo.FALLO, letraTexto, 0, estado != Estado.EN_CURSO);
    }

    /** true si la letra en esa posición ya fue descubierta. */
    public boolean estaDescubierta(int posicion) {
        return letrasProbadas.contains(palabra.letraEn(posicion));
    }

    public String getMascara() {
        return palabra.mascara(letrasProbadas);
    }

    public boolean estaTerminada() {
        return estado != Estado.EN_CURSO;
    }

    public String getJugador() {
        return jugador;
    }

    public Palabra getPalabra() {
        return palabra;
    }

    public Estado getEstado() {
        return estado;
    }

    public int getErrores() {
        return errores;
    }

    public int getIntentosRestantes() {
        return MAX_ERRORES - errores;
    }

    public Set<Character> getLetrasProbadas() {
        return Collections.unmodifiableSet(letrasProbadas);
    }

    /** Registro listo para guardar en historial.txt (solo tiene sentido al terminar). */
    public RegistroHistorial toRegistro() {
        if (!estaTerminada()) {
            throw new IllegalStateException("La partida aún no ha terminado.");
        }
        String resultado = estado == Estado.VICTORIA ? "Victoria" : "Derrota";
        return new RegistroHistorial(jugador, palabra.getPalabra(), resultado, errores);
    }
}
