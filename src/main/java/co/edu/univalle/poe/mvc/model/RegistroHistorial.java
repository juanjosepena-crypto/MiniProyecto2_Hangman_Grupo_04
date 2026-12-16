package co.edu.univalle.poe.mvc.model;

/**
 * Una línea de historial.txt: nombre,palabra,resultado,errores.
 * Ejemplo: {@code Sara,palabra,Victoria,2}
 */
public record RegistroHistorial(String jugador, String palabra, String resultado, int errores) {

    public String toLinea() {
        return jugador + "," + palabra + "," + resultado + "," + errores;
    }

    /**
     * Convierte una línea del archivo en un registro.
     *
     * @throws IllegalArgumentException si la línea no tiene el formato esperado
     */
    public static RegistroHistorial desdeLinea(String linea) {
        String[] partes = linea.split(",", -1);
        if (partes.length != 4) {
            throw new IllegalArgumentException("Línea de historial con formato inválido: " + linea);
        }
        try {
            return new RegistroHistorial(partes[0].trim(), partes[1].trim(), partes[2].trim(),
                    Integer.parseInt(partes[3].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cantidad de errores inválida en: " + linea, e);
        }
    }
}
