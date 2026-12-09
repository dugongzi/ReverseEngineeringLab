package com.wanfengyyds.muxue.pages.fragment1.gpshook;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.wanfengyyds.muxue.databinding.ActivityGpsHookBinding;
import com.wanfengyyds.muxue.utils.ApkTools;
import com.wanfengyyds.muxue.utils.ClickAnimate;
import com.wanfengyyds.muxue.utils.LogX;

import java.util.Locale;

public class GpsActivity extends AppCompatActivity {
    private ActivityGpsHookBinding binding;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final int LOCATION_REQUEST_INTERVAL = 10000; // 10秒
    private static final int LOCATION_TIMEOUT = 30000; // 30秒超时
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Handler timeoutHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGpsHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        timeoutHandler = new Handler(Looper.getMainLooper());

        binding.getGps.setOnClickListener(view -> {
            new ClickAnimate(view);
            checkAndRequestLocation();
        });
        binding.openUrll.setOnClickListener(view -> {
            new ClickAnimate(view);
            new ApkTools(this).openUrl("https://lbs.qq.com/getPoint");
        });
    }

    private void checkAndRequestLocation() {
        // 检查权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Toast.makeText(this, "请开启GPS", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            return;
        }

        // 先尝试获取最后一次已知位置（快速响应）
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null) {
                            Location lastLocation = task.getResult();
                            LogX.d("Last known location: " + lastLocation);
                            updateLocationUI(lastLocation);
                        } else {
                            // 如果最后一次位置不可用，则请求新位置
                            requestNewLocationWithTimeout();
                        }
                    });
        }
    }

    private void requestNewLocationWithTimeout() {
        // 设置超时回调
        timeoutHandler.postDelayed(() -> {
            Toast.makeText(this, "获取位置超时，请确保在开阔地带", Toast.LENGTH_SHORT).show();
            stopLocationUpdates();
        }, LOCATION_TIMEOUT);

        // 创建位置请求
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(LOCATION_REQUEST_INTERVAL);
        locationRequest.setFastestInterval(LOCATION_REQUEST_INTERVAL / 2);

        // 创建位置回调
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult != null) {
                    Location location = locationResult.getLastLocation();
                    updateLocationUI(location);
                    stopLocationUpdates(); // 获取到位置后停止更新
                }
            }
        };

        // 请求位置更新
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest,
                    locationCallback,
                    Looper.getMainLooper());
        }
    }

    private void stopLocationUpdates() {
        timeoutHandler.removeCallbacksAndMessages(null);
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    private void updateLocationUI(Location location) {
        if (location != null) {
            double latitude = location.getLatitude();//纬度
            double longitude = location.getLongitude();//经度
            float accuracy = location.getAccuracy();//精度
            ApkTools apkTools = new ApkTools(this);
            LogX.d("GPS", "Latitude: " + latitude + ", Longitude: " + longitude + ", Accuracy: " + accuracy);
            String locationText = String.format(Locale.getDefault(),
                    "纬度: %.6f\n经度: %.6f\n精度: %.1f米",
                    latitude, longitude, accuracy);

            String cptx = String.format(Locale.getDefault(), "%.6f,%.6f", latitude, longitude);

            apkTools.copyToClipboard(cptx);
            Toast.makeText(this, "已复制经纬度到剪贴板", Toast.LENGTH_SHORT).show();

            binding.getGpsValue.setText(locationText);
            Toast.makeText(this, "定位成功: " + locationText, Toast.LENGTH_LONG).show();
        } else {
            binding.getGpsValue.setText("无法获取有效位置");
            Toast.makeText(this, "无法获取位置", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "需要位置权限才能获取GPS", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
    }
}