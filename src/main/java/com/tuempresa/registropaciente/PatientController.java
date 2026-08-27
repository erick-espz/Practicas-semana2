package com.tuempresa.registropaciente;

import com.tuempresa.registropaciente.dao.PacienteFileDao;
import com.tuempresa.registropaciente.interfaces.PacientesDao;
import com.tuempresa.registropaciente.modelos.Paciente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class PatientController {

    @FXML
    private TextField nombresField;
    @FXML
    private TextField apellidosField;
    @FXML
    private DatePicker fechaNacimientoPicker;

    @FXML
    private TableView<Paciente> pacienteTable;
    @FXML
    private TableColumn<Paciente, Integer> idColumn;
    @FXML
    private TableColumn<Paciente, String> nombresColumn;
    @FXML
    private TableColumn<Paciente, String> apellidosColumn;
    @FXML
    private TableColumn<Paciente, LocalDate> fechaNacimientoColumn;

    @FXML
    private Label statusLabel;

    private final PacientesDao pacientesDao = new PacienteFileDao();
    private final ObservableList<Paciente> pacientes = FXCollections.observableArrayList();
    private Paciente pacienteSeleccionado;
    private int siguienteId;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nombresColumn.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        apellidosColumn.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        fechaNacimientoColumn.setCellValueFactory(new PropertyValueFactory<>("fechaNacimiento"));

        pacientes.setAll(pacientesDao.listarTodos());
        pacienteTable.setItems(pacientes);

        siguienteId = pacientes.stream().mapToInt(Paciente::getId).max().orElse(0) + 1;

        pacienteTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });
    }

    @FXML
    protected void onAgregarClick() {
        if (!validarCampos()) {
            return;
        }
        Paciente nuevo = new Paciente(siguienteId++, nombresField.getText().trim(),
                apellidosField.getText().trim(), fechaNacimientoPicker.getValue());
        pacientesDao.agregar(nuevo);
        pacientes.add(nuevo);
        mostrarMensaje("Paciente agregado correctamente.");
        limpiarFormulario();
    }

    @FXML
    protected void onActualizarClick() {
        if (pacienteSeleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para actualizar.");
            return;
        }
        if (!validarCampos()) {
            return;
        }
        pacienteSeleccionado.setNombres(nombresField.getText().trim());
        pacienteSeleccionado.setApellidos(apellidosField.getText().trim());
        pacienteSeleccionado.setFechaNacimiento(fechaNacimientoPicker.getValue());
        pacientesDao.actualizar(pacienteSeleccionado);
        pacienteTable.refresh();
        mostrarMensaje("Paciente actualizado correctamente.");
        limpiarFormulario();
    }

    @FXML
    protected void onEliminarClick() {
        Paciente seleccionado = pacienteTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar al paciente " + seleccionado.getNombres() + " " + seleccionado.getApellidos() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText(null);

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.YES) {
                pacientesDao.eliminar(seleccionado.getId());
                pacientes.remove(seleccionado);
                mostrarMensaje("Paciente eliminado.");
                limpiarFormulario();
            }
        });
    }

    @FXML
    protected void onLimpiarClick() {
        limpiarFormulario();
    }

    private void cargarEnFormulario(Paciente p) {
        pacienteSeleccionado = p;
        nombresField.setText(p.getNombres());
        apellidosField.setText(p.getApellidos());
        fechaNacimientoPicker.setValue(p.getFechaNacimiento());
    }

    private void limpiarFormulario() {
        pacienteSeleccionado = null;
        nombresField.clear();
        apellidosField.clear();
        fechaNacimientoPicker.setValue(null);
        pacienteTable.getSelectionModel().clearSelection();
    }

    private boolean validarCampos() {
        if (nombresField.getText().trim().isEmpty() || apellidosField.getText().trim().isEmpty()) {
            mostrarError("Nombres y apellidos son obligatorios.");
            return false;
        }
        if (fechaNacimientoPicker.getValue() == null) {
            mostrarError("Selecciona la fecha de nacimiento.");
            return false;
        }
        if (fechaNacimientoPicker.getValue().isAfter(LocalDate.now())) {
            mostrarError("La fecha de nacimiento no puede ser futura.");
            return false;
        }
        return true;
    }

    private void mostrarMensaje(String mensaje) {
        statusLabel.setStyle("-fx-text-fill: #2e7d32;");
        statusLabel.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        statusLabel.setStyle("-fx-text-fill: #c62828;");
        statusLabel.setText(mensaje);
    }
}