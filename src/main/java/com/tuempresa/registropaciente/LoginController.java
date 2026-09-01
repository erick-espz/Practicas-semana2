package com.tuempresa.registropaciente;

import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
// Importaciones para abrir una nueva ventana
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class LoginController {

    @FXML
    private ImageView candadoImageView;
    @FXML
    private TextField usuarioField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    @FXML
    protected void onIngresarClick(ActionEvent event) {
        String usuario = usuarioField.getText();
        String password = passwordField.getText();

        // 1. VALIDACIÓN DEL LOGIN
        // Aquí debes poner tu lógica real (ej. consultar base de datos)
        // Usamos "admin" y "1234" como ejemplo:
        if ("admin".equals(usuario) && "admin123".equals(password)) {
            errorLabel.setText(""); // Limpiar mensaje de error si lo hubiera
            mostrarCandadoDesbloqueado(); // Iniciar la animación
        } else {
            errorLabel.setText("Usuario o contraseña incorrectos");
        }
    }

    private void mostrarCandadoDesbloqueado() {
        // Desaparece el candado cerrado
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), candadoImageView);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(event -> {
            // Cambiamos la imagen por el candado abierto
            Image candadoAbierto = new Image(getClass().getResourceAsStream("imagen/CandadoDesbloqueado.png"));
            candadoImageView.setImage(candadoAbierto);

            // Aparece el candado abierto
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), candadoImageView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            // 2. ACCIÓN DESPUÉS DE MOSTRAR EL CANDADO ABIERTO
            // Cuando termine de mostrarse el candado abierto, pasamos a la siguiente pantalla
            fadeIn.setOnFinished(e -> abrirPantallaPrincipal());

            fadeIn.play();
        });

        fadeOut.play();
    }

    private void abrirPantallaPrincipal() {
        try {
            // Carga la siguiente vista (asegúrate de que "patient-view.fxml" existe)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("patient-view.fxml"));
            Parent root = loader.load();

            // Obtener el escenario (Stage) actual a partir de cualquier elemento de la vista
            Stage stage = (Stage) usuarioField.getScene().getWindow();

            // Cambiar la escena
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Registro de Pacientes - Panel Principal");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Error al cargar la siguiente pantalla.");
        }
    }
}