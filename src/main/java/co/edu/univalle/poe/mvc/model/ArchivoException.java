package co.edu.univalle.poe.mvc.model;

/** Error al leer o escribir palabras.txt / historial.txt, con un mensaje para el usuario. */
public class ArchivoException extends Exception {
    public ArchivoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
