package com.example.weather;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder> {
    private List<ForecastItem> forecastItems = new ArrayList<>();
    private Context context;
    private static final String[] DAYS_OF_WEEK = {"ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ"};
    //Сайт использует при передаче нумерацию с воскресенья => мы делаем так же для предотвращения костылей
    public ForecastAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public ForecastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forecast, parent, false);
        return new ForecastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastViewHolder holder, int position) {
        ForecastItem item = forecastItems.get(position);
        //День недели
        holder.dayText.setText(item.getDayOfWeek());
        //Иконка
        String resourceName = "ic_" + item.getIconCode();
        int resId = context.getResources().getIdentifier(resourceName, "drawable", context.getPackageName());
        holder.weatherIcon.setImageResource(resId);
        //Температура
        holder.tempMaxText.setText(String.format("%.0f°", item.getTempMax()));
        holder.tempMinText.setText(String.format("%.0f°", item.getTempMin()));
    }

    @Override
    public int getItemCount() {
        return forecastItems.size();
    }

    public void updateForecast(List<ForecastItem> newItems) {
        this.forecastItems = newItems;
        notifyDataSetChanged();
    }

    static class ForecastViewHolder extends RecyclerView.ViewHolder {
        TextView dayText;
        ImageView weatherIcon;
        TextView tempMaxText;
        TextView tempMinText;

        ForecastViewHolder(View itemView) {
            super(itemView);
            dayText = itemView.findViewById(R.id.dayText);
            weatherIcon = itemView.findViewById(R.id.weatherIcon);
            tempMaxText = itemView.findViewById(R.id.tempMaxText);
            tempMinText = itemView.findViewById(R.id.tempMinText);
        }
    }

    public static class ForecastItem {
        private final long timestamp;
        private final double tempMax;
        private final double tempMin;
        private final String iconCode;

        public ForecastItem(long timestamp, double tempMax, double tempMin, String iconCode) {
            this.timestamp = timestamp;
            this.tempMax = tempMax;
            this.tempMin = tempMin;
            this.iconCode = iconCode;
        }

        public String getDayOfWeek() {
            Date date = new Date(timestamp * 1000);
            return DAYS_OF_WEEK[date.getDay()];
        }

        public double getTempMax() {
            return tempMax;
        }

        public double getTempMin() {
            return tempMin;
        }

        public String getIconCode() {
            return iconCode;
        }
    }
} 