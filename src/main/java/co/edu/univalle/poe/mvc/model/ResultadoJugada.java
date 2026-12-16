package co.edu.univalle.poe.mvc.model;

/**
 * Lo que ocurrió al procesar una tecla. El controlador lo usa para decidir
 * qué mensaje mostrar; el modelo no sabe nada de la interfaz.
 *
 * @param tipo         categoría de la jugada
 * @param letra        letra procesada (o el carácter recibido si es inválido)
 * @param ocurrencias  veces que aparece la letra en la palabra (solo en ACIERTO)
 * @param terminoPartida true únicamente en la jugada que cierra la partida
 */
public record ResultadoJugada(Tipo tipo, String letra, int ocurrencias, boolean terminoPartida) {

    public enum Tipo {
        /** La letra está en la palabra y no se había probado. */
        ACIERTO,
        /** La letra no está en la palabra y no se había probado: descuenta un intento. */
        FALLO,
        /** La letra ya se había probado: no cambia los intentos. */
        REPETIDA,
        /** El dato no es una letra válida: no cambia los intentos. */
        INVALIDA,
        /** La partida ya terminó: no se procesa la jugada. */
        PARTIDA_TERMINADA
    }
}
