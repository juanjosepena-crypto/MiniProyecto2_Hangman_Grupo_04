/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.univalle.poe.mvc.model;

import java.util.List;

/**
 *
 * @author juanmiguelsalcedogaray
 */
public class historial {
    private List<Partida> listadoPartidas;

    
    public historial(List<Partida> listadoPartidas){
        this.listadoPartidas = listadoPartidas;
    }
    public void agregarPartida(Partida partida){
        listadoPartidas.add(partida);
    }
}
