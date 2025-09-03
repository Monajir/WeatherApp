package com.weatherapp.weatherapp.controller;

import com.weatherapp.weatherapp.model.WeatherData;
import com.weatherapp.weatherapp.service.WeatherService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.geometry.Pos;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

public class WeatherController implements Initializable {

    @FXML private VBox mainContainer;
    @FXML private TextField cityTextField;
    @FXML private Button searchButton;
    @FXML private Button themeToggleButton;
    @FXML private Label locationLabel;
    @FXML private Label dateTimeLabel;
    @FXML private Label currentTempLabel;
    @FXML private Label tempRangeLabel;
    @FXML private Label conditionLabel;
    @FXML private Label humidityLabel;
    @FXML private Label windSpeedLabel;
    @FXML private Label uvIndexLabel;
    @FXML private Label feelsLikeLabel;
    @FXML private HBox hourlyForecastContainer;
    @FXML private VBox dailyForecastContainer;
    @FXML private ProgressIndicator loadingIndicator;
    @FXML private Label errorLabel;
    // Add this to your controller fields
    @FXML private VBox historyContainer;

    private WeatherService weatherService;
    private boolean isDarkMode = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        weatherService = new WeatherService();

        // Setup search functionality
        searchButton.setOnAction(e -> searchWeather());
        cityTextField.setOnAction(e -> searchWeather());

        // Theme toggle
        themeToggleButton.setOnAction(e -> toggleTheme());

        // Load default city weather
        loadDefaultWeather();

        // Hide error label initially
        errorLabel.setVisible(false);
        loadingIndicator.setVisible(false);
        historyContainer.setSpacing(10);
        historyContainer.setPadding(new Insets(10));
    }

    private void loadDefaultWeather() {
        searchWeatherForCity("Dhaka");
    }

    @FXML
    private void searchWeather() {
        String city = cityTextField.getText().trim();
        if (!city.isEmpty()) {
            searchWeatherForCity(city);
        }
    }

    private void searchWeatherForCity(String city) {
        showLoading(true);
        hideError();

        Task<WeatherData> weatherTask = new Task<WeatherData>() {
            @Override
            protected WeatherData call() throws Exception {
                return weatherService.getCurrentWeather(city);
            }
        };

        weatherTask.setOnSucceeded(e -> {
            WeatherData weather = weatherTask.getValue();
            if (weather != null) {
                updateWeatherDisplay(weather);
                loadForecast(city);
            } else {
                showError("Could not fetch weather data");
            }
            showLoading(false);
        });

        weatherTask.setOnFailed(e -> {
            showError("Error: " + weatherTask.getException().getMessage());
            showLoading(false);
        });

        Thread weatherThread = new Thread(weatherTask);
        weatherThread.setDaemon(true);
        weatherThread.start();
    }

    private void loadForecast(String city) {
        // Load hourly forecast
        CompletableFuture.supplyAsync(() -> {
            try {
                return weatherService.getHourlyForecast(city);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }).thenAcceptAsync(forecast -> {
            if (forecast != null && !forecast.isEmpty()) {
                Platform.runLater(() -> updateHourlyForecast(forecast));
            }
        });

        // Load daily forecast
        CompletableFuture.supplyAsync(() -> {
            try {
                return weatherService.getDailyForecast(city);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }).thenAcceptAsync(forecast -> {
            if (forecast != null && !forecast.isEmpty()) {
                Platform.runLater(() -> updateDailyForecast(forecast));
            }
        });

        // Load historical data (NEW)
        CompletableFuture.supplyAsync(() -> {
            try {
                return weatherService.getLastSevenDaysWeather(city);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }).thenAcceptAsync(historicalData -> {
            if (historicalData != null && !historicalData.isEmpty()) {
                Platform.runLater(() -> displayHistoricalWeather(historicalData));
            }
        });
    }

    private void updateWeatherDisplay(WeatherData weather) {
        locationLabel.setText(weather.getLocation());

        // Format current date and time
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMM d HH:mm");
        dateTimeLabel.setText(now.format(formatter));

        currentTempLabel.setText(Math.round(weather.getTemperature()) + "°C");
        tempRangeLabel.setText("↑ " + Math.round(weather.getMaxTemp()) + "° ↓ " + Math.round(weather.getMinTemp()) + "°");
        conditionLabel.setText(weather.getCondition());

        // Update additional info
        humidityLabel.setText(Math.round(weather.getHumidity()) + "%");
        windSpeedLabel.setText(Math.round(weather.getWindSpeed()) + " km/h");
        uvIndexLabel.setText("UV " + weather.getUvIndex());
        feelsLikeLabel.setText("Feels like " + Math.round(weather.getFeelsLike()) + "°");
    }

    private void updateHourlyForecast(java.util.List<WeatherData> hourlyForecast) {
        hourlyForecastContainer.getChildren().clear();

        for (int i = 0; i < Math.min(4, hourlyForecast.size()); i++) {
            WeatherData hourData = hourlyForecast.get(i);
            VBox hourBox = createHourlyForecastItem(hourData);
            hourlyForecastContainer.getChildren().add(hourBox);
        }
    }

    private VBox createHourlyForecastItem(WeatherData hourData) {
        VBox hourBox = new VBox(3);
        hourBox.setAlignment(Pos.CENTER);
        hourBox.setPrefWidth(60);
        hourBox.setPrefHeight(60);

        // Time label
        Label timeLabel = new Label(hourData.getTime());
        timeLabel.getStyleClass().add("hourly-time");
        timeLabel.setStyle("-fx-font-size: 10px;");

        // Weather icon (using emoji for now)
        Label iconLabel = new Label(getWeatherEmoji(hourData.getCondition()));
        iconLabel.getStyleClass().add("weather-icon");
        iconLabel.setStyle("-fx-font-size: 18px;");

        // Temperature
        Label tempLabel = new Label(Math.round(hourData.getTemperature()) + "°");
        tempLabel.getStyleClass().add("hourly-temp");
        tempLabel.setStyle("-fx-font-size: 12px;");

        hourBox.getChildren().addAll(timeLabel, iconLabel, tempLabel);
        return hourBox;
    }

    private void updateDailyForecast(java.util.List<WeatherData> dailyForecast) {
        dailyForecastContainer.getChildren().clear();

        for (int i = 0; i < Math.min(7, dailyForecast.size()); i++) {
            WeatherData dayData = dailyForecast.get(i);
            HBox dayBox = createDailyForecastItem(dayData);
            dailyForecastContainer.getChildren().add(dayBox);
        }
    }

    private HBox createDailyForecastItem(WeatherData dayData) {
        HBox dayBox = new HBox(10);
        dayBox.setAlignment(Pos.CENTER_LEFT);
        dayBox.setPrefWidth(340);
        dayBox.setPrefHeight(35);

        // Day name
        Label dayLabel = new Label(dayData.getDay());
        dayLabel.setPrefWidth(70);
        dayLabel.getStyleClass().add("daily-day");
        dayLabel.setStyle("-fx-font-size: 12px;");

        // Weather icon
        Label iconLabel = new Label(getWeatherEmoji(dayData.getCondition()));
        iconLabel.getStyleClass().add("weather-icon");
        iconLabel.setStyle("-fx-font-size: 16px;");
        iconLabel.setPrefWidth(30);

        // Condition
        Label conditionLabel = new Label(dayData.getCondition());
        conditionLabel.setPrefWidth(120);
        conditionLabel.getStyleClass().add("daily-condition");
        conditionLabel.setStyle("-fx-font-size: 11px;");

        // Temperature range
        Label tempLabel = new Label("↑ " + Math.round(dayData.getMaxTemp()) + "° ↓ " + Math.round(dayData.getMinTemp()) + "°");
        tempLabel.getStyleClass().add("daily-temp");
        tempLabel.setStyle("-fx-font-size: 12px;");

        dayBox.getChildren().addAll(dayLabel, iconLabel, conditionLabel, tempLabel);
//        dayBox.getChildren().addAll(dayLabel, conditionLabel, tempLabel);
        return dayBox;
    }

    private String getWeatherEmoji(String condition) {
        if (condition == null) return "☀";

        String lowerCondition = condition.toLowerCase();
        if (lowerCondition.contains("sunny") || lowerCondition.contains("clear")) {
            return "☀";
        } else if (lowerCondition.contains("cloud")) {
            return "☁";
        } else if (lowerCondition.contains("rain") || lowerCondition.contains("drizzle")) {
            return "🌧";
        } else if (lowerCondition.contains("storm") || lowerCondition.contains("thunder")) {
            return "⛈";
        } else if (lowerCondition.contains("snow")) {
            return "❄";
        } else if (lowerCondition.contains("mist") || lowerCondition.contains("fog")) {
            return "🌫";
        }
        return "☀";
    }

    @FXML
    private void toggleTheme() {
        isDarkMode = !isDarkMode;

        if (isDarkMode) {
            mainContainer.getStyleClass().remove("light-theme");
            mainContainer.getStyleClass().add("dark-theme");
            themeToggleButton.setText("🌞");
        } else {
            mainContainer.getStyleClass().remove("dark-theme");
            mainContainer.getStyleClass().add("light-theme");
            themeToggleButton.setText("🌙");
        }
    }

    private void showLoading(boolean show) {
        Platform.runLater(() -> {
            loadingIndicator.setVisible(show);
            loadingIndicator.setManaged(show);
        });
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        });
    }

    private void hideError() {
        Platform.runLater(() -> {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        });
    }


    // Add this method to your controller
    @FXML
    private void displayHistoricalWeather(List<WeatherData> historicalData) {
        historyContainer.getChildren().clear();

        if (historicalData == null || historicalData.isEmpty()) {
            Label noDataLabel = new Label("No historical data available");
            noDataLabel.getStyleClass().add("error-label");
            historyContainer.getChildren().add(noDataLabel);
            return;
        }

        for (WeatherData dayData : historicalData) {
            HBox dayBox = new HBox(15);
            dayBox.getStyleClass().add("history-day-box");
            dayBox.setAlignment(Pos.CENTER_LEFT);
            dayBox.setPadding(new Insets(10, 15, 10, 15));

            // Day and date
            VBox dateBox = new VBox(3);
            Label dayLabel = new Label(dayData.getDay());
            dayLabel.getStyleClass().add("history-day-label");
            dayLabel.setFont(Font.font("System Bold", 14));

            Label dateLabel = new Label(dayData.getDate());
            dateLabel.getStyleClass().add("history-date-label");
            dateLabel.setFont(Font.font(10));

            dateBox.getChildren().addAll(dayLabel, dateLabel);

            // Weather icon and condition
            VBox conditionBox = new VBox(3);
            Label conditionIcon = new Label(getWeatherEmoji(dayData.getCondition()));
            conditionIcon.getStyleClass().add("history-icon");
            conditionIcon.setFont(Font.font(20));

            Label conditionLabel = new Label(dayData.getCondition());
            conditionLabel.getStyleClass().add("history-condition-label");
            conditionLabel.setFont(Font.font(12));

            conditionBox.getChildren().addAll(conditionIcon, conditionLabel);
            conditionBox.setAlignment(Pos.CENTER);

            // Temperature range
            VBox tempBox = new VBox(3);
            Label maxTempLabel = new Label(String.format("↑ %.1f°", dayData.getMaxTemp()));
            maxTempLabel.getStyleClass().add("history-temp-max");

            Label minTempLabel = new Label(String.format("↓ %.1f°", dayData.getMinTemp()));
            minTempLabel.getStyleClass().add("history-temp-min");

            tempBox.getChildren().addAll(maxTempLabel, minTempLabel);
            tempBox.setAlignment(Pos.CENTER_RIGHT);

            // Additional details (humidity, precipitation)
            VBox detailsBox = new VBox(3);
            Label precipLabel = new Label(String.format("💧 %.1fmm", dayData.getTotalPrecip()));
            precipLabel.getStyleClass().add("history-detail");

            Label humidityLabel = new Label(String.format("💨 %.0f%%", dayData.getAvgHumidity()));
            humidityLabel.getStyleClass().add("history-detail");

            detailsBox.getChildren().addAll(precipLabel, humidityLabel);

            // Add all components to the day box
            dayBox.getChildren().addAll(dateBox, conditionBox, tempBox, detailsBox);

            // Add to container
            historyContainer.getChildren().add(dayBox);
        }
    }

}