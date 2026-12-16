package co.edu.univalle.poe.mvc;

import co.edu.univalle.poe.mvc.controller.HangmanController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("view/inicial.fxml"));
        Parent root = loader.load();
        HangmanController controller = loader.getController();

        Scene scene = new Scene(root);
        controller.configurarTeclado(scene);

        stage.setTitle("Hangman · El ahorcado");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
