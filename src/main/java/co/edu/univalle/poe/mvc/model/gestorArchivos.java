/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.univalle.poe.mvc.model;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author juanmiguelsalcedogaray
 */
public class gestorArchivos {
    private File rutaHistorial = new File("historial.txt");

    public void guardarPartida(Partida partida) throws IOException {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(rutaHistorial)){

        }
        catch(IOException e){
            System.out.println("No se pudo escribir archivo");
        }
    }
    public void cargarPartida(Partida partida){

    }
}
