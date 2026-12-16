package co.edu.univalle.poe.mvc.model;

import java.util.Set;

/**
 * Palabra secreta de una partida. Se guarda como String en minúsculas y
 * sabe responder qué posiciones ocupa una letra y cómo se ve según las
 * letras que ya se han descubierto.
 */
public class Palabra {
    private final String valorPalabra;

    public Palabra(String palabra) {
        if (palabra == null || palabra.isBlank()) {
            throw new IllegalArgumentException("La palabra secreta no puede estar vacía.");
        }
        this.valorPalabra = palabra.trim().toLowerCase();
    }

    public String getPalabra() {
        return valorPalabra;
    }

    public int getLongitud() {
        return valorPalabra.length();
    }

    public char letraEn(int posicion) {
        return valorPalabra.charAt(posicion);
    }

    public boolean contiene(char letra) {
        return valorPalabra.indexOf(letra) >= 0;
    }

    /** Cantidad de veces que aparece la letra en la palabra. */
    public int ocurrencias(char letra) {
        int total = 0;
        for (int i = 0; i < valorPalabra.length(); i++) {
            if (valorPalabra.charAt(i) == letra) {
                total++;
            }
        }
        return total;
    }

    /** true si todas las letras de la palabra están en el conjunto dado. */
    public boolean estaCompleta(Set<Character> letrasDescubiertas) {
        for (int i = 0; i < valorPalabra.length(); i++) {
            if (!letrasDescubiertas.contains(valorPalabra.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Representación de la palabra con '_' en las letras no descubiertas.
     * Ej: «palabra» con {a} -> "_ a _ a _ _ a".
     */
    public String mascara(Set<Character> letrasDescubiertas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valorPalabra.length(); i++) {
            char c = valorPalabra.charAt(i);
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(letrasDescubiertas.contains(c) ? c : '_');
        }
        return sb.toString();
    }
}
