package com.tuempresa.registropaciente;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class PatientApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/tuempresa/registropaciente/patient-view.fxml"));

        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Patient");
        stage.setScene(scene);
        stage.show();



    }
}
