package ru.kafpin.lab7.fx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        ru.kafpin.lab7.fx.MainController controller = new ru.kafpin.lab7.fx.MainController();
        Scene scene = new Scene(controller.createView(), 760, 480);
        stage.setTitle("ЛБ7 — Клиент REST API (JavaFX + JSON)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}