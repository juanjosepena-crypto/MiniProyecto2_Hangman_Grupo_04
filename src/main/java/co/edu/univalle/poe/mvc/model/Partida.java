//palabra, jugador, numero de intentos
package co.edu.univalle.poe.mvc.model;
public class Partida{
    private String adivinar;
    private String player;
    private int intentos;
    public Partida(String palabra, String player, int intentos){
        this.adivinar = palabra; 
        this.player = player;
        this.intentos = intentos;
    }
    public String getPartidaPalabra(){
        return adivinar;
    }
    public String getNombreJugador(){
        return player;
    }
    public int getNumeroIntentos(){
        return intentos;
    }
}