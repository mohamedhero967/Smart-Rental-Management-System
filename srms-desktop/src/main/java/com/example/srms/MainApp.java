package com.example.srms;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/srms/views/admin-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Smart Rental Management - Admin");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) { launch(); }
}