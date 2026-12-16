package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.ArchivoException;
import co.edu.univalle.poe.mvc.model.GestorArchivos;
import co.edu.univalle.poe.mvc.model.Palabra;
import co.edu.univalle.poe.mvc.model.Partida;
import co.edu.univalle.poe.mvc.model.RegistroHistorial;
import co.edu.univalle.poe.mvc.model.ResultadoJugada;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Controlador de inicial.fxml. Recibe los eventos de la vista (botones y
 * teclado), delega las reglas en el modelo ({@link Partida},
 * {@link GestorArchivos}) y actualiza los controles con el nuevo estado.
 */
public class HangmanController {

    private static final String ESTILO_CASILLA =
            "-fx-background-color: #ffffff; -fx-border-color: #8c8c8c; -fx-border-width: 1;";
    private static final String ESTILO_CASILLA_REVELADA =
            "-fx-background-color: #fff4e5; -fx-border-color: #8c8c8c; -fx-border-width: 1;";

    @FXML private TextField txtNombreJugador;
    @FXML private Button btnNuevaPartida;
    @FXML private Button btnVerHistorial;
    @FXML private HBox hboxPalabraSecreta;
    @FXML private Label lblEstado;
    @FXML private Label lblIntentos;
    @FXML private Label lblMensaje;

    private GestorArchivos gestorArchivos = new GestorArchivos();
    private Partida partida;

    @FXML
    private void initialize() {
        hboxPalabraSecreta.getChildren().clear();
        lblEstado.setText("Escribe tu nombre y pulsa Nueva partida");
        lblIntentos.setText("Intentos restantes: " + Partida.MAX_ERRORES + " de " + Partida.MAX_ERRORES);
        lblMensaje.setText("");
    }

    /** Permite inyectar otro gestor (p. ej. con rutas distintas). */
    public void setGestorArchivos(GestorArchivos gestorArchivos) {
        this.gestorArchivos = gestorArchivos;
    }

    /**
     * Registra el manejador de teclado sobre la escena. Se usa un filtro de
     * KEY_TYPED para que cada letra se procese directamente, aunque el foco
     * esté en otro control, y sin que se escriba en el campo de nombre.
     */
    public void configurarTeclado(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_TYPED, this::onTeclaPulsada);
    }

    // ------------------------------------------------------------------ eventos

    @FXML
    private void onNuevaPartida() {
        String nombre;
        try {
            nombre = Partida.validarNombre(txtNombreJugador.getText());
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
            return;
        }

        Palabra palabra;
        try {
            palabra = gestorArchivos.elegirPalabraAleatoria();
        } catch (ArchivoException e) {
            // Nueva partida queda disponible para reintentar
            partida = null;
            hboxPalabraSecreta.getChildren().clear();
            lblEstado.setText("No se pudo iniciar la partida");
            lblIntentos.setText("Intentos restantes: " + Partida.MAX_ERRORES + " de " + Partida.MAX_ERRORES);
            lblMensaje.setText(e.getMessage());
            return;
        }

        partida = new Partida(nombre, palabra);
        crearCasillas(palabra.getLongitud());
        lblEstado.setText("Pulsa una letra en el teclado");
        lblMensaje.setText("¡Suerte, " + nombre + "! La palabra tiene " + palabra.getLongitud() + " letras.");
        actualizarVista();
        // quitar el foco del campo de nombre para que se note que se juega con el teclado
        hboxPalabraSecreta.requestFocus();
    }

    @FXML
    private void onVerHistorial() {
        if (!gestorArchivos.existeHistorial()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Historial", "No hay partidas guardadas.");
            return;
        }
        List<RegistroHistorial> registros;
        try {
            registros = gestorArchivos.leerHistorial();
        } catch (ArchivoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Historial", e.getMessage());
            return;
        }
        if (registros.isEmpty()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Historial", "No hay partidas guardadas.");
            return;
        }
        mostrarTablaHistorial(registros);
    }

    private void onTeclaPulsada(KeyEvent event) {
        if (partida == null || partida.estaTerminada()) {
            // sin partida en curso el teclado funciona normal (p. ej. escribir el nombre)
            return;
        }
        String caracter = event.getCharacter();
        if (caracter == null || caracter.isEmpty() || caracter.equals(KeyEvent.CHAR_UNDEFINED)) {
            return;
        }
        event.consume();
        procesarJugada(caracter);
    }

    // ------------------------------------------------------------ lógica de vista

    private void procesarJugada(String caracter) {
        ResultadoJugada resultado = partida.intentarLetra(caracter);
        String letra = resultado.letra().toUpperCase();

        switch (resultado.tipo()) {
            case ACIERTO -> lblMensaje.setText(resultado.ocurrencias() == 1
                    ? "La letra " + letra + " aparece 1 vez."
                    : "La letra " + letra + " aparece " + resultado.ocurrencias() + " veces.");
            case FALLO -> lblMensaje.setText("La letra " + letra + " no está en la palabra.");
            case REPETIDA -> lblMensaje.setText("Ya probaste la letra " + letra + ". No pierdes intentos.");
            case INVALIDA -> lblMensaje.setText("«" + describir(caracter)
                    + "» no es una letra válida (usa a-z o ñ, sin tildes). No pierdes intentos.");
            case PARTIDA_TERMINADA -> { return; }
        }

        actualizarVista();

        if (resultado.terminoPartida()) {
            finalizarPartida();
        }
    }

    /** Se ejecuta una sola vez por partida: en la jugada que la termina. */
    private void finalizarPartida() {
        boolean victoria = partida.getEstado() == Partida.Estado.VICTORIA;
        lblEstado.setText(victoria ? "Victoria" : "Derrota");
        revelarPalabra();
        String detalle = "La palabra era «" + partida.getPalabra().getPalabra().toUpperCase() + "».";
        try {
            gestorArchivos.guardarPartida(partida.toRegistro());
            lblMensaje.setText(detalle + " Resultado guardado en el historial.");
        } catch (ArchivoException e) {
            // el resultado (casillas + Victoria/Derrota) sigue visible
            lblMensaje.setText(detalle + " " + e.getMessage());
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    private void crearCasillas(int cantidad) {
        hboxPalabraSecreta.getChildren().clear();
        for (int i = 0; i < cantidad; i++) {
            Label casilla = new Label("");
            casilla.setAlignment(Pos.CENTER);
            casilla.setPrefSize(40, 40);
            casilla.setMinSize(40, 40);
            casilla.setStyle(ESTILO_CASILLA);
            casilla.setFont(Font.font("System", FontWeight.BOLD, 16));
            hboxPalabraSecreta.getChildren().add(casilla);
        }
    }

    /** Copia el estado del modelo en las casillas y el contador de intentos. */
    private void actualizarVista() {
        Palabra palabra = partida.getPalabra();
        for (int i = 0; i < palabra.getLongitud(); i++) {
            Label casilla = (Label) hboxPalabraSecreta.getChildren().get(i);
            casilla.setText(partida.estaDescubierta(i)
                    ? String.valueOf(palabra.letraEn(i)).toUpperCase() : "");
        }
        lblIntentos.setText("Intentos restantes: " + partida.getIntentosRestantes()
                + " de " + Partida.MAX_ERRORES);
    }

    private void revelarPalabra() {
        Palabra palabra = partida.getPalabra();
        for (int i = 0; i < palabra.getLongitud(); i++) {
            Label casilla = (Label) hboxPalabraSecreta.getChildren().get(i);
            if (casilla.getText().isEmpty()) {
                casilla.setText(String.valueOf(palabra.letraEn(i)).toUpperCase());
                casilla.setStyle(ESTILO_CASILLA_REVELADA);
            }
        }
    }

    private void mostrarTablaHistorial(List<RegistroHistorial> registros) {
        TableView<RegistroHistorial> tabla = new TableView<>(FXCollections.observableArrayList(registros));
        tabla.getColumns().add(columna("Jugador", r -> r.jugador()));
        tabla.getColumns().add(columna("Palabra", r -> r.palabra()));
        tabla.getColumns().add(columna("Resultado", r -> r.resultado()));
        TableColumn<RegistroHistorial, Integer> colErrores = new TableColumn<>("Errores");
        colErrores.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().errores()));
        tabla.getColumns().add(colErrores);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPrefSize(460, 300);

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Historial");
        alerta.setHeaderText("Partidas guardadas: " + registros.size());
        alerta.getDialogPane().setContent(tabla);
        alerta.showAndWait();
    }

    private static TableColumn<RegistroHistorial, String> columna(
            String titulo, java.util.function.Function<RegistroHistorial, String> valor) {
        TableColumn<RegistroHistorial, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(c -> new SimpleStringProperty(valor.apply(c.getValue())));
        return col;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private static String describir(String caracter) {
        char c = caracter.charAt(0);
        return switch (c) {
            case ' ' -> "Espacio";
            case '\r', '\n' -> "Enter";
            case '\t' -> "Tab";
            case '\b' -> "Retroceso";
            default -> Character.isISOControl(c) ? "Tecla especial" : caracter;
        };
    }
}
