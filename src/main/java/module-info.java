module com.tuempresa.registropaciente {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    opens com.tuempresa.registropaciente to javafx.fxml;
    opens com.tuempresa.registropaciente.modelos to javafx.base;

    exports com.tuempresa.registropaciente;
    exports com.tuempresa.registropaciente.modelos;
}