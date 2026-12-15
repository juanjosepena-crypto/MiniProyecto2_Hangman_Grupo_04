package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import co.edu.univalle.poe.mvc.model.Partida;

public class Main extends Application{
    @Override
    public void start(Stage stage) throws Exception{
        Partida partida = new Partida("Hola", "Pepito", 0);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/inicial.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setTitle("Hangman Prueba");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
