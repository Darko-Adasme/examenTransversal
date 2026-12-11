package com.example.motorsur1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MotorSurApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MotorSurApplication.class.getResource("/com/example/motorsur1/MainView.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 1050, 620);
        scene.getStylesheets().add(MotorSurApplication.class.getResource("/com/example/motorsur1/css/styles.css").toExternalForm());

        stage.setTitle("MotorSur - Gestión de Taller Mecánico");
        stage.setScene(scene);
        stage.show();
    }
}