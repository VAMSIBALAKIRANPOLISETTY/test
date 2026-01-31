package com.example.weatherapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Top-level POJO for the OpenWeatherMap API response.
 * Uses @SerializedName to map JSON keys to Java fields.
 */
public class WeatherResponse {

    @SerializedName("weather")
    public List<Weather> weather;

    @SerializedName("main")
    public Main main;

    @SerializedName("name")
    public String cityName;

    // Inner class for the "main" JSON object
    public static class Main {
        @SerializedName("temp")
        public double temperature;

        @SerializedName("humidity")
        public int humidity;
    }

    // Inner class for the "weather" JSON array element
    public static class Weather {
        @SerializedName("description")
        public String description;

        @SerializedName("main")
        public String mainStatus; // e.g., "Clear", "Clouds"
    }
}
