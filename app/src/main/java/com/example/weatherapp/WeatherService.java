package com.example.weatherapp;

import com.example.weatherapp.model.WeatherResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit interface for OpenWeatherMap API
 */
public interface WeatherService {

    /**
     * Fetches the current weather for a specific city.
     * @param city The name of the city.
     * @param apiKey Your API key.
     * @param units The units for temperature (e.g., "metric" for Celsius).
     * @return A Retrofit Call object wrapping the WeatherResponse.
     */
    @GET("weather")
    Call<WeatherResponse> getCurrentWeather(
            @Query("q") String city,
            @Query("appid") String apiKey,
            @Query("units") String units
    );
}
