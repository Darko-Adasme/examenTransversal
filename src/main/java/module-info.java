module com.example.motorsur1 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.motorsur1 to javafx.fxml;
    exports com.example.motorsur1;
}