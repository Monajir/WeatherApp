package com.weatherapp.weatherapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class WeatherApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("weather-view.fxml"));
            Scene scene = new Scene(loader.load(), 400, 700);

            // Add CSS styling
            scene.getStylesheets().add(getClass().getResource("/css/weather-app.css").toExternalForm());

            primaryStage.setTitle("Weather App");
            primaryStage.setScene(scene);
//            primaryStage.setResizable(false);

            // Set application icon if available
            try {
                primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icons/weather-icon.png")));
            } catch (Exception e) {
                System.out.println("Could not load app icon");
            }

            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}