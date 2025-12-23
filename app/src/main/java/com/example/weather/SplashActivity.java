package com.example.weather;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

//Может удалить это всё? Загрузка всё равно мгновенная - этот экран почти не показывается

public class SplashActivity extends AppCompatActivity implements LocationListener {
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;
    private static final int LOCATION_TIMEOUT = 10000;
    private LocationManager locationManager;
    private Handler timeoutHandler;
    private boolean isLocationObtained = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        timeoutHandler = new Handler();

        requestLocationPermissions();
    }

    private void requestLocationPermissions() { //Проверка наличия доступа к GPS телефона
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            
            ActivityCompat.requestPermissions(this,
                new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                },
                LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            //Попытка получить последнюю локацию
            Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (lastLocation != null) {
                proceedToMainActivity(lastLocation);
                return;
            }
            locationManager.requestLocationUpdates( //Запрашиваем обновление от GPS
                LocationManager.GPS_PROVIDER, 1000, 0, this
            );
            timeoutHandler.postDelayed(new Runnable() { //Таймаут в случае проблем с интернетом
                @Override
                public void run() {
                    if (!isLocationObtained) {
                        proceedToMainActivity(null);
                    }
                }
            }, LOCATION_TIMEOUT);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                proceedToMainActivity(null);
            }
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        proceedToMainActivity(location);
    }

    private void proceedToMainActivity(Location location) {
        if (isLocationObtained) return;
        isLocationObtained = true;

        locationManager.removeUpdates(this);
        timeoutHandler.removeCallbacksAndMessages(null);

        Intent intent = new Intent(this, MainActivity.class);
        if (location != null) {
            intent.putExtra("latitude", location.getLatitude());
            intent.putExtra("longitude", location.getLongitude());
        }
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        locationManager.removeUpdates(this);
        timeoutHandler.removeCallbacksAndMessages(null);
    }
} 