package com.example.weather;

import android.content.Context;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

public class WeatherBackground {

    public static void setBackgroundForWeather(Context context, ImageView backgroundView, String iconCode) {
        int backgroundResId;
        
        //Получаем погоду как код из дух чисел + день/ночь как последний знак в строке
        String condition = iconCode.substring(0, 2);
        boolean isDay = iconCode.endsWith("d");
        
        switch (condition) {
            case "01": //01d, 01n - чистое небо
                backgroundResId = isDay ? R.raw.clear_sky_day : R.raw.clear_sky_night;
                break;
            case "02": //02d, 02n - небольшая облачность
                backgroundResId = isDay ? R.raw.few_clouds_day : R.raw.few_clouds_night;
                break;
            case "03": //03d, 03n - средняя облачность => пропускаем к следующему
            case "04": //04d, 04n - облачно
                backgroundResId = isDay ? R.raw.cloudy_day : R.raw.cloudy_night;
                break;
            case "09": //09d, 09n - сплошной дождь, нет большой разницы => пропускаем к следующему
            case "10": //10d, 10n - дождь
                backgroundResId = isDay ? R.raw.rain_day : R.raw.rain_night;
                break;
            case "11": //11d, 11n - гроза
                backgroundResId = R.raw.thunder;
                break;
            case "13": //13d, 13n - снег
                backgroundResId = isDay ? R.raw.snow_day : R.raw.snow_night;
                break;
            case "50": //50d, 50n - туман
                backgroundResId = isDay ? R.raw.mist_day : R.raw.mist_night;
                break;
            default:
                backgroundResId = isDay ? R.raw.clear_sky_day : R.raw.clear_sky_night;
                break;
        }

        Glide.with(context) //Заменяем задний фон с помощью Glide
            .asGif()
            .load(backgroundResId)
            .transition(DrawableTransitionOptions.withCrossFade(1000))
            .centerCrop()
            .into(backgroundView);
    }
} 