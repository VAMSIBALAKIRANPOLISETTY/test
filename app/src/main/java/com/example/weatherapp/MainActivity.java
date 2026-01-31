package com.example.weatherapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.weatherapp.model.WeatherResponse;
import com.example.weatherapp.network.ApiClient;
import com.example.weatherapp.network.WeatherService;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    // UI Components
    private EditText editTextCity;
    private Button buttonSearch;
    private ProgressBar progressBar;
    private LinearLayout weatherLayout;
    private TextView textViewCityName, textViewTemperature, textViewDescription, textViewHumidity;
    private TextView textViewError;

    // Networking
    private WeatherService weatherService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        initViews();

        // Initialize Retrofit service
        weatherService = ApiClient.getClient().create(WeatherService.class);

        // Set listener for the search button
        buttonSearch.setOnClickListener(v -> {
            String city = editTextCity.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeatherData(city);
            } else {
                Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Binds all UI components from the layout file.
     */
    private void initViews() {
        editTextCity = findViewById(R.id.editTextCity);
        buttonSearch = findViewById(R.id.buttonSearch);
        progressBar = findViewById(R.id.progressBar);
        weatherLayout = findViewById(R.id.weatherLayout);
        textViewCityName = findViewById(R.id.textViewCityName);
        textViewTemperature = findViewById(R.id.textViewTemperature);
        textViewDescription = findViewById(R.id.textViewDescription);
        textViewHumidity = findViewById(R.id.textViewHumidity);
        textViewError = findViewById(R.id.textViewError);
    }

    /**
     * Fetches weather data from the API using Retrofit.
     * @param city The city to fetch weather for.
     */
    private void fetchWeatherData(String city) {
        // Show loading state
        showLoading(true);

        // Use the API key from BuildConfig
        String apiKey = BuildConfig.OPENWEATHER_API_KEY;
        String units = "metric"; // For Celsius

        Call<WeatherResponse> call = weatherService.getCurrentWeather(city, apiKey, units);

        // Asynchronous network call
        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(@NonNull Call<WeatherResponse> call, @NonNull Response<WeatherResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    // Update UI with successful response
                    updateUI(response.body());
                } else {
                    // Handle API errors (e.g., city not found)
                    String errorMessage = "Error: " + response.code() + " " + response.message();
                    if (response.code() == 404) {
                        errorMessage = "City not found.";
                    }
                    showError(errorMessage);
                    Log.e(TAG, "API Error: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<WeatherResponse> call, @NonNull Throwable t) {
                // Handle network failures (e.g., no internet)
                showLoading(false);
                showError("Network Error: " + t.getMessage());
                Log.e(TAG, "Network Failure: " + t.getMessage());
            }
        });
    }

    /**
     * Updates the UI with data from the WeatherResponse.
     * @param data The successful WeatherResponse object.
     */
    private void updateUI(WeatherResponse data) {
        weatherLayout.setVisibility(View.VISIBLE);
        textViewError.setVisibility(View.GONE);

        textViewCityName.setText(data.cityName);
        textViewTemperature.setText(String.format(Locale.getDefault(), "%.1f°C", data.main.temperature));
        textViewHumidity.setText(String.format(Locale.getDefault(), "Humidity: %d%%", data.main.humidity));

        // The 'weather' field is a list, get the first item
        if (data.weather != null && !data.weather.isEmpty()) {
            textViewDescription.setText(data.weather.get(0).description);
        }
    }

    /**
     * Shows/hides the loading indicator and main content.
     * @param isLoading True to show progress bar, false to hide.
     */
    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        weatherLayout.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        textViewError.setVisibility(View.GONE);
    }

    /**
     * Displays an error message to the user.
     * @param message The error message to display.
     */
    private void showError(String message) {
        weatherLayout.setVisibility(View.GONE);
        textViewError.setVisibility(View.VISIBLE);
        textViewError.setText(message);
    }
}
