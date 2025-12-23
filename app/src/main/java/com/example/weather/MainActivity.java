package com.example.weather;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private TextView cityNameText, temperatureText, humidityText, descriptionText, windText;
    private ImageView weatherIcon, backgroundGif;
    private Button refreshButton;
    private EditText cityNameInput;
    private RecyclerView forecastRecyclerView;
    private ForecastAdapter forecastAdapter;
    private static final String API_KEY = "9cb9ed13336c8925d842c5dae8bfb023"; //Скрыть в тексте?

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        cityNameText = findViewById(R.id.cityNameText);
        temperatureText = findViewById(R.id.temperatureText);
        humidityText = findViewById(R.id.humidityText);
        windText = findViewById(R.id.windText);
        descriptionText = findViewById(R.id.descriptionText);
        weatherIcon = findViewById(R.id.weatherIcon);
        backgroundGif = findViewById(R.id.backgroundGif);
        refreshButton = findViewById(R.id.fetchWeatherButton);
        cityNameInput = findViewById(R.id.cityNameInput);
        forecastRecyclerView = findViewById(R.id.forecastRecyclerView);

        forecastAdapter = new ForecastAdapter(this); //Создание адаптера для прогноза на несколько дней
        forecastRecyclerView.setAdapter(forecastAdapter);
        forecastRecyclerView.setLayoutManager(
            new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String cityName = cityNameInput.getText().toString();
                if (!cityName.isEmpty()) {
                    FetchWeatherData(cityName);
                    FetchForecastData(cityName);
                } else {
                    cityNameInput.setError("Пожалуйста введите имя города");
                }
            }
        });

        //Получаем данные из GPS через интент - нужно разрешение от пользователя
        double latitude = getIntent().getDoubleExtra("latitude", 0);
        double longitude = getIntent().getDoubleExtra("longitude", 0);
        
        if (latitude != 0 && longitude != 0) {
            FetchWeatherDataByLocation(latitude, longitude);
            FetchForecastDataByLocation(latitude, longitude);
        } else { //Или дефолтный город
            FetchWeatherData("Yoshkar-Ola");
            FetchForecastData("Yoshkar-Ola");
        }
    }

    private void FetchWeatherDataByLocation(double latitude, double longitude) {
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + latitude + "&lon=" + longitude + "&appid=" + API_KEY + "&units=metric&lang=ru";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();
            try {
                Response response = client.newCall(request).execute();
                String result = response.body().string();
                runOnUiThread(() -> updateUI(result));
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Ошибка получения данных: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    //Получение данных погоды с помощью данных GPS
    private void FetchForecastDataByLocation(double latitude, double longitude) {
        String url = "https://api.openweathermap.org/data/2.5/forecast?lat=" + latitude + "&lon=" + longitude + "&appid=" + API_KEY + "&units=metric&lang=ru";
        fetchForecastFromUrl(url);
    }

    //Или получение данных погоды с помощью имени города
    private void FetchWeatherData(String cityName) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + cityName + "&appid=" + API_KEY + "&units=metric&lang=ru";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();
            try {
                Response response = client.newCall(request).execute();
                String result = response.body().string();
                runOnUiThread(() -> updateUI(result));
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Ошибка получения данных: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void FetchForecastData(String cityName) {
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + cityName + "&appid=" + API_KEY + "&units=metric&lang=ru";
        fetchForecastFromUrl(url);
    }

    private void fetchForecastFromUrl(String url) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).build();
            try {
                Response response = client.newCall(request).execute();
                String result = response.body().string();
                runOnUiThread(() -> updateForecastUI(result));
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Ошибка получения прогноза: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void updateUI(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONObject main = jsonObject.getJSONObject("main");
                double temperature = main.getDouble("temp");
                double humidity = main.getDouble("humidity");
                double windSpeed = jsonObject.getJSONObject("wind").getDouble("speed");
                String description = jsonObject.getJSONArray("weather").getJSONObject(0).getString("description");
                String iconCode = jsonObject.getJSONArray("weather").getJSONObject(0).getString("icon");
                
                //Обновляем иконки
                String resourceName = "ic_" + iconCode;
                int resId = getResources().getIdentifier(resourceName, "drawable", getPackageName());
                weatherIcon.setImageResource(resId);

                //Обновляем задний план согласно иконке основной погоды
                WeatherBackground.setBackgroundForWeather(this, backgroundGif, iconCode);

                cityNameText.setText(jsonObject.getString("name"));
                temperatureText.setText(String.format("%.0f°", temperature));
                humidityText.setText(String.format("%.0f%%", humidity));
                windText.setText(String.format("%.0f м/с", windSpeed));
                descriptionText.setText(description);
            } catch (JSONException e) { //Если проблема с json-ом
                e.printStackTrace();
                Toast.makeText(this, "Ошибка обработки данных: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateForecastUI(String result) {
        if (result != null) {
            try {
                JSONObject jsonObject = new JSONObject(result);
                JSONArray list = jsonObject.getJSONArray("list");
                
                //Группировка прогнозов по дням для нахождения мин\макс температуры
                Map<Long, ForecastAdapter.ForecastItem> dailyForecasts = new HashMap<>();
                
                for (int i = 0; i < list.length(); i++) {
                    JSONObject forecast = list.getJSONObject(i);
                    long timestamp = forecast.getLong("dt");
                    //Округляем до начала дня
                    long dayTimestamp = timestamp - (timestamp % 86400); //Секунды в дне - переводим в юниты UNIX
                    
                    JSONObject main = forecast.getJSONObject("main");
                    double temp = main.getDouble("temp");
                    String iconCode = forecast.getJSONArray("weather").getJSONObject(0).getString("icon");
                    
                    if (!dailyForecasts.containsKey(dayTimestamp)) { //Первый прогноз дня
                        dailyForecasts.put(dayTimestamp, new ForecastAdapter.ForecastItem(dayTimestamp, temp, temp, iconCode));
                    } else { //Или обновляем виджет
                        ForecastAdapter.ForecastItem existing = dailyForecasts.get(dayTimestamp);
                        dailyForecasts.put(dayTimestamp, new ForecastAdapter.ForecastItem(dayTimestamp, Math.max(temp, existing.getTempMax()),
                         Math.min(temp, existing.getTempMin()), iconCode));
                    }
                }
                
                //Преобразуем в лист и обновляем список прогнозов
                List<ForecastAdapter.ForecastItem> forecastItems = new ArrayList<>(dailyForecasts.values());
                forecastAdapter.updateForecast(forecastItems);
                
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "Ошибка обработки прогноза: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}