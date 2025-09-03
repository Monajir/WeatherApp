package com.weatherapp.weatherapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weatherapp.weatherapp.model.WeatherData;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WeatherService {

    private static final String API_KEY = System.getenv("API_KEY"); // Replace with your actual API key
    private static final String BASE_URL = "http://api.weatherapi.com/v1";
    private final ObjectMapper objectMapper;
    private final CloseableHttpClient httpClient;

    public WeatherService() {
        this.objectMapper = new ObjectMapper();
        this.httpClient = HttpClients.createDefault();
    }

    public WeatherData getCurrentWeather(String city) throws Exception {
        if (API_KEY.equals("YOUR_API_KEY")) {
            // Return mock data if no API key is set
            return getMockCurrentWeather(city);
        }

        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = BASE_URL + "/current.json?key=" + API_KEY + "&q=" + encodedCity + "&aqi=yes";

        HttpGet request = new HttpGet(url);

        try (var response = httpClient.execute(request)) {
            String jsonResponse = EntityUtils.toString(response.getEntity());

            if (response.getCode() != 200) {
                throw new Exception("Failed to fetch weather data: " + response.getCode());
            }

            return parseCurrentWeather(jsonResponse);
        }
    }

    public List<WeatherData> getHourlyForecast(String city) throws Exception {
        if (API_KEY.equals("YOUR_API_KEY")) {
            return getMockHourlyForecast();
        }

        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = BASE_URL + "/forecast.json?key=" + API_KEY + "&q=" + encodedCity + "&hours=24";

        HttpGet request = new HttpGet(url);

        try (var response = httpClient.execute(request)) {
            String jsonResponse = EntityUtils.toString(response.getEntity());

            if (response.getCode() != 200) {
                throw new Exception("Failed to fetch hourly forecast: " + response.getCode());
            }

            return parseHourlyForecast(jsonResponse);
        }
    }

    public List<WeatherData> getDailyForecast(String city) throws Exception {
        if (API_KEY.equals("YOUR_API_KEY")) {
            return getMockDailyForecast();
        }

        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = BASE_URL + "/forecast.json?key=" + API_KEY + "&q=" + encodedCity + "&days=3";

        HttpGet request = new HttpGet(url);

        try (var response = httpClient.execute(request)) {
            String jsonResponse = EntityUtils.toString(response.getEntity());

            if (response.getCode() != 200) {
                throw new Exception("Failed to fetch daily forecast: " + response.getCode());
            }

            return parseDailyForecast(jsonResponse);
        }
    }

    private WeatherData parseCurrentWeather(String jsonResponse) throws IOException {
        JsonNode root = objectMapper.readTree(jsonResponse);
        JsonNode location = root.get("location");
        JsonNode current = root.get("current");

        WeatherData weather = new WeatherData();
        weather.setLocation(location.get("name").asText() + ", " + location.get("country").asText());
        weather.setTemperature(current.get("temp_c").asDouble());
        weather.setFeelsLike(current.get("feelslike_c").asDouble());
        weather.setCondition(current.get("condition").get("text").asText());
        weather.setHumidity(current.get("humidity").asDouble());
        weather.setWindSpeed(current.get("wind_kph").asDouble());
//        weather.setMaxTemp(current.get("maxtemp_c").asDouble());
//        weather.setMinTemp(current.get("mintemp_c").asDouble());
        weather.setMaxTemp(weather.getTemperature() + 2); // Add small buffer
        weather.setMinTemp(weather.getTemperature() - 5); // Subtract small buffer
        weather.setUvIndex(current.get("uv").asDouble());

        return weather;
    }

    private List<WeatherData> parseHourlyForecast(String jsonResponse) throws IOException {
        List<WeatherData> hourlyData = new ArrayList<>();
        JsonNode root = objectMapper.readTree(jsonResponse);
        JsonNode forecastDay = root.get("forecast").get("forecastday").get(0);
        JsonNode hourArray = forecastDay.get("hour");

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (int i = 0; i < hourArray.size() && i < 24; i += 3) { // Every 3 hours
            JsonNode hour = hourArray.get(i);
            WeatherData hourData = new WeatherData();

            String timeString = hour.get("time").asText();
            LocalDateTime dateTime = LocalDateTime.parse(timeString, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            hourData.setTime(dateTime.format(timeFormatter));

            hourData.setTemperature(hour.get("temp_c").asDouble());
            hourData.setCondition(hour.get("condition").get("text").asText());

            hourlyData.add(hourData);
        }

        return hourlyData;
    }

    private List<WeatherData> parseDailyForecast(String jsonResponse) throws IOException {
        List<WeatherData> dailyData = new ArrayList<>();
        JsonNode root = objectMapper.readTree(jsonResponse);
        JsonNode forecastDays = root.get("forecast").get("forecastday");

        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEEE");

        for (JsonNode dayNode : forecastDays) {
            WeatherData dayData = new WeatherData();
            JsonNode day = dayNode.get("day");

            String dateString = dayNode.get("date").asText();
            LocalDateTime date = LocalDateTime.parse(dateString + "T00:00:00");
            dayData.setDay(date.format(dayFormatter));

            dayData.setMaxTemp(day.get("maxtemp_c").asDouble());
            dayData.setMinTemp(day.get("mintemp_c").asDouble());
            dayData.setCondition(day.get("condition").get("text").asText());

            dailyData.add(dayData);
        }

        return dailyData;
    }

    public List<WeatherData> getLastSevenDaysWeather(String city) throws Exception {
        if (API_KEY.equals("YOUR_API_KEY")) {
            return getMockDailyForecast(); // Reuse the existing mock data
        }

        List<WeatherData> historicalData = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 1; i <= 7; i++) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);

            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
            String url = BASE_URL + "/history.json?key=" + API_KEY + "&q=" + encodedCity + "&dt=" + dateStr;

            HttpGet request = new HttpGet(url);

            try (var response = httpClient.execute(request)) {
                String jsonResponse = EntityUtils.toString(response.getEntity());

                if (response.getCode() != 200) {
                    throw new Exception("Failed to fetch historical data for " + dateStr + ": " + response.getCode());
                }

                WeatherData dayData = parseHistoricalWeather(jsonResponse, date);
                historicalData.add(dayData);
            }

//            // Add a small delay between requests to avoid rate limiting
//            Thread.sleep(200);
        }

        // Reverse to show oldest first
        Collections.reverse(historicalData);
        return historicalData;
    }

    private WeatherData parseHistoricalWeather(String jsonResponse, LocalDate date) throws IOException {
        JsonNode root = objectMapper.readTree(jsonResponse);
        JsonNode forecastDay = root.get("forecast").get("forecastday").get(0);
        JsonNode day = forecastDay.get("day");

        WeatherData weather = new WeatherData();
        weather.setDay(date.format(DateTimeFormatter.ofPattern("EEEE")));
        weather.setDate(date.toString());
        weather.setMaxTemp(day.get("maxtemp_c").asDouble());
        weather.setMinTemp(day.get("mintemp_c").asDouble());
        weather.setAvgTemp(day.get("avgtemp_c").asDouble());
        weather.setCondition(day.get("condition").get("text").asText());
        weather.setTotalPrecip(day.get("totalprecip_mm").asDouble());
        weather.setMaxWindSpeed(day.get("maxwind_kph").asDouble());
        weather.setAvgHumidity(day.get("avghumidity").asDouble());

        return weather;
    }

    // Mock data methods for testing without API key
    private WeatherData getMockCurrentWeather(String city) {
        WeatherData mock = new WeatherData();
        mock.setLocation(city + ", UK");
        mock.setTemperature(16);
        mock.setMaxTemp(18);
        mock.setMinTemp(10);
        mock.setFeelsLike(17);
        mock.setCondition("Mostly Cloudy");
        mock.setHumidity(68);
        mock.setWindSpeed(14);
        mock.setUvIndex(2);
        return mock;
    }

    private List<WeatherData> getMockHourlyForecast() {
        List<WeatherData> mockData = new ArrayList<>();
        String[] times = {"05:00", "06:00", "07:00", "08:00"};
        double[] temps = {23, 20, 17, 16};
        String[] conditions = {"Sunny", "Cloudy", "Cloudy", "Rain"};

        for (int i = 0; i < 4; i++) {
            WeatherData data = new WeatherData();
            data.setTime(times[i]);
            data.setTemperature(temps[i]);
            data.setCondition(conditions[i]);
            mockData.add(data);
        }

        return mockData;
    }

    private List<WeatherData> getMockDailyForecast() {
        List<WeatherData> mockData = new ArrayList<>();
        String[] days = {"Today", "Tomorrow", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        double[] maxTemps = {18, 17, 19, 22, 20, 18, 16};
        double[] minTemps = {10, 10, 12, 15, 13, 11, 9};
        String[] conditions = {"Light Rain Showers", "Sunny", "Partly Cloudy", "Sunny", "Cloudy", "Light Rain", "Cloudy"};

        for (int i = 0; i < 7; i++) {
            WeatherData data = new WeatherData();
            data.setDay(days[i]);
            data.setMaxTemp(maxTemps[i]);
            data.setMinTemp(minTemps[i]);
            data.setCondition(conditions[i]);
            mockData.add(data);
        }

        return mockData;
    }

    public void close() throws IOException {
        if (httpClient != null) {
            httpClient.close();
        }
    }
}