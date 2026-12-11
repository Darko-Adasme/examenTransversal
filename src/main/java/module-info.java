module com.example.motorsur1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.motorsur1 to javafx.fxml;
    opens com.example.motorsur1.controller to javafx.fxml;
    opens com.example.motorsur1.model to javafx.base;
    exports com.example.motorsur1;
}