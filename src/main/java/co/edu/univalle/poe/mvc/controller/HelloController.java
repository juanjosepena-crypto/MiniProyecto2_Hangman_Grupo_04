package co.edu.univalle.poe.mvc.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class HelloController {
    private int intentos = 6;
    @FXML
    private Label welcomeText;
    @FXML
    private Label lblIntentos;
    @FXML
    private Label lblMensaje;
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
    @FXML
    private void onKeyPressed(KeyEvent event) {
        KeyCode letra = event.getCode();
        String palabra = "Palabra";
        if(palabra.contains(letra.toString())){

        }
        else if(!palabra.contains(letra.toString()) && intentos > 0){
            intentos = intentos - 1;
            lblIntentos.setText("Intentos restantes" + intentos + " de 6");
        }
        else{
            mostraraviso("Mensaje de perdida", "Perdiste la partida, si quieres volver a iniciar");
            gestorArchivos.guardarPartida(palabra, );
        }


    }
    private void mostraraviso(String titulo, String mensaje){
        Alert alerta = new Aler(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setContentText(mensaje);
    }
    @FXML
    protected void onNuevaPartidaButton() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
