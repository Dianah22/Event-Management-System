package com.example.macambule2333603;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class MapActivity extends AppCompatActivity {

    // Request code for permission
    private static final int LOCATION_REQUEST_CODE = 100;

    // Used to access device location
    private FusedLocationProviderClient fusedLocationClient;

    // UI components
    private TextView txtLocation;
    private Button btnGetLocation, btnOpenMap;

    // Variables to store coordinates
    double lat = 0.0, lng = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Link UI components
        txtLocation = findViewById(R.id.txtLocation);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnOpenMap = findViewById(R.id.btnOpenMap);

        // Initialize location provider
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Button to get location
        btnGetLocation.setOnClickListener(v -> getLocation());

        // Button to open map app
        btnOpenMap.setOnClickListener(v -> {
            // Create geo URI with coordinates
            Uri uri = Uri.parse("geo:" + lat + "," + lng + "?q=" + lat + "," + lng);

            // Open external map application
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        });
    }

    // Method to get user location
    private void getLocation() {
        // Check if permission is granted
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            // Request permission if not granted
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_REQUEST_CODE);
            return;
        }

        // Get last known location
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        // Store latitude and longitude
                        lat = location.getLatitude();
                        lng = location.getLongitude();

                        // Display location on screen
                        txtLocation.setText("Lat: " + lat + "\nLng: " + lng);
                    } else {
                        txtLocation.setText("Location not available");
                    }
                });
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            // Retry getting location after permission granted
            getLocation();
        }
    }
}
