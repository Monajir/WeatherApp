package com.weatherapp.weatherapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherData {

    private String location;
    private double temperature;
    private double maxTemp;
    private double minTemp;
    private double feelsLike;
    private String condition;
    private double humidity;
    private double windSpeed;
    private double uvIndex;
    private String time;
    private String day;
    private String date;
    private Double avgTemperature;
    private double totalPrecipitation;
    private double maxWindSpeed;
    private double avghumidity;
    private double precipitation;

    // Default constructor
    public WeatherData() {}

    // Constructor for current weather
    public WeatherData(String location, double temperature, String condition,
                       double humidity, double windSpeed, double uvIndex) {
        this.location = location;
        this.temperature = temperature;
        this.condition = condition;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.uvIndex = uvIndex;
    }

    // Getters and Setters
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getMaxTemp() {
        return maxTemp;
    }

    public void setMaxTemp(double maxTemp) {
        this.maxTemp = maxTemp;
    }

    public double getMinTemp() {
        return minTemp;
    }

    public void setMinTemp(double minTemp) {
        this.minTemp = minTemp;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public void setFeelsLike(double feelsLike) {
        this.feelsLike = feelsLike;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(double uvIndex) {
        this.uvIndex = uvIndex;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public double getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(double precipitation) {
        this.precipitation = precipitation;
    }

    @Override
    public String toString() {
        return "WeatherData{" +
                "location='" + location + '\'' +
                ", temperature=" + temperature +
                ", condition='" + condition + '\'' +
                ", humidity=" + humidity +
                ", windSpeed=" + windSpeed +
                ", time='" + time + '\'' +
                '}';
    }

    public void setDate(String string) {
        this.date = string;
    }

    public String getDate() {
        return date;
    }
    public void setAvgTemp(double avgtempC) {
        this.avgTemperature = avgtempC;
    }

    public double getAvgTemp() {
        return avgTemperature;
    }

    public void setTotalPrecip(double totalprecipMm) {
        this.totalPrecipitation = totalprecipMm;
    }

    public double getTotalPrecip() {
        return totalPrecipitation;
    }

    public void setMaxWindSpeed(double maxwindKph) {
        this.maxWindSpeed = maxwindKph;
    }

    public double getMaxWindSpeed() {
        return maxWindSpeed;
    }

    public void setAvgHumidity(double avghumidity) {
        this.avghumidity = avghumidity;
    }

    public double getAvgHumidity() {
        return avghumidity;
    }
}