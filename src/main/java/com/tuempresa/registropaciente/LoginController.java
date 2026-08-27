package com.tuempresa.registropaciente;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usuarioField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final LoginService loginService = new LoginService();
    private int intentosFallidos = 0;
    private static final int MAX_INTENTOS = 3;

    @FXML
    protected void onIngresarClick() {
        String usuario = usuarioField.getText().trim();
        String password = passwordField.getText();

        if (usuario.isEmpty() || password.isEmpty()) {
            mostrarError("Ingresa usuario y contraseña.");
            return;
        }

        if (loginService.autenticar(usuario, password)) {
            abrirVentanaPrincipal();
            return;
        }

        intentosFallidos++;
        limpiarCampos();

        if (intentosFallidos >= MAX_INTENTOS) {
            mostrarError("Demasiados intentos fallidos. Cierra la aplicacion e intenta mas tarde.");
            usuarioField.setDisable(true);
            passwordField.setDisable(true);
        } else {
            mostrarError("Usuario o contraseña incorrectos.");
        }
    }

    private void limpiarCampos() {
        usuarioField.clear();
        passwordField.clear();
        usuarioField.requestFocus();
    }

    private void mostrarError(String mensaje) {
        errorLabel.setText(mensaje);
    }

    private void abrirVentanaPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tuempresa/registropaciente/patient-view.fxml"));
            Scene escenaPacientes = new Scene(loader.load());

            Stage stage = (Stage) usuarioField.getScene().getWindow();
            stage.setTitle("Registro de Pacientes");
            stage.setScene(escenaPacientes);
        } catch (IOException e) {
            mostrarError("No se pudo abrir la aplicacion.");
        }
    }
}