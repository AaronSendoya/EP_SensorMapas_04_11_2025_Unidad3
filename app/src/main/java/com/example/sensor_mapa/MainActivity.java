package com.example.sensor_mapa;

import android.Manifest;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final int REQ_LOCATION = 101;

    private GoogleMap myMap;

    // Acelerómetro
    TextView xCoor, yCoor, zCoor, estado, precision;

    // Giroscopio
    TextView gxCoor, gyCoor, gzCoor, estadoG, precisionG;

    // Magnetómetro
    TextView mxCoor, myCoor, mzCoor, estadoM, precisionM;

    SensorManager gestorSensores;
    Sensor acelerometro;
    Sensor giroscopio;
    Sensor magnetometro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);



        // Acelerómetro
        xCoor = findViewById(R.id.xcoor);
        yCoor = findViewById(R.id.ycoor);
        zCoor = findViewById(R.id.zcoor);
        estado = findViewById(R.id.estado);
        precision = findViewById(R.id.precision);

        // Giroscopio
        gxCoor = findViewById(R.id.gxcoor);
        gyCoor = findViewById(R.id.gycoor);
        gzCoor = findViewById(R.id.gzcoor);
        estadoG = findViewById(R.id.estadoG);
        precisionG = findViewById(R.id.precisionG);


        gestorSensores = (SensorManager) getSystemService(SENSOR_SERVICE);

        acelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        giroscopio = gestorSensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        magnetometro = gestorSensores.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene acelerómetro", Toast.LENGTH_LONG).show();
        }

        if (giroscopio != null) {
            gestorSensores.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene giroscopio", Toast.LENGTH_LONG).show();
        }

        if (magnetometro != null) {
            gestorSensores.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene magnetómetro", Toast.LENGTH_LONG).show();
        }

        //MAPA
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map_container);
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.map_container, mapFragment)
                    .commitNow();
        }
//        // Restore persisted places before the map renders
//        restorePlaces();
//        mapFragment.getMapAsync(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        int type = event.sensor.getType();

        if (type == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            xCoor.setText(String.format("X: %.2f", x));
            yCoor.setText(String.format("Y: %.2f", y));
            zCoor.setText(String.format("Z: %.2f", z));

            double magnitud = Math.sqrt(x * x + y * y + z * z);
            if (magnitud > 11) {
                estado.setText("¡Demasiado movimiento!");
            } else if (magnitud < 9) {
                estado.setText("¡Estás inclinando mucho el teléfono!");
            } else {
                estado.setText("Todo estable. ¡Buen control de gravedad!");
            }
        }

        if (type == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            gxCoor.setText(String.format("X: %.2f", x));
            gyCoor.setText(String.format("Y: %.2f", y));
            gzCoor.setText(String.format("Z: %.2f", z));

            double omega = Math.sqrt(x * x + y * y + z * z);
            if (omega > 3.0) {
                estadoG.setText("Rotación alta");
            } else if (omega > 0.5) {
                estadoG.setText("Rotación moderada");
            } else {
                estadoG.setText("Sin rotación notable");
            }
        }


    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String mensaje;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                mensaje = "Precisión baja";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                mensaje = "Precisión baja";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                mensaje = "Precisión media";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                mensaje = "Precisión alta";
                break;
            default:
                mensaje = "Estado desconocido";
        }

        int type = sensor.getType();
        if (type == Sensor.TYPE_ACCELEROMETER) {
            precision.setText(mensaje);
        } else if (type == Sensor.TYPE_GYROSCOPE) {
            precisionG.setText(mensaje);
        }
    }

//    @Override
//    public void onMapReady(@NonNull GoogleMap googleMap) {
//        myMap = googleMap;
//
//        // Mantener lógica existente del marcador de demo si no hay lugares aún
//        LatLng santaCruz = new LatLng(-17.78629, -63.18117);
//        MarkerOptions demoOptions = new MarkerOptions().position(santaCruz).title("Santa Cruz puej perrito");
//        demoOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
//        myMap.addMarker(demoOptions);
//
////        if (familyPlaces.isEmpty()) {
////            myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(santaCruz, 10f));
////        }
////
////        renderAllMarkers(); // Re-dibujar lugares guardados tras rotación/inicio
//    }



    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                REQ_LOCATION);
    }

    private void centerOnMyLocation() {
        if (!hasLocationPermission()) {
            requestLocationPermission();
            return;
        }
        if (myMap != null) {
            try { myMap.setMyLocationEnabled(true); } catch (SecurityException ignored) {}
            LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
            Location loc = null;
            if (lm != null) {
                try { if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) loc = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ? lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) : null; } catch (SecurityException ignored) {}
                if (loc == null) {
                    try { if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER); } catch (SecurityException ignored) {}
                }
            }
            if (loc != null) {
                LatLng me = new LatLng(loc.getLatitude(), loc.getLongitude());
                myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(me, 15f));
            } else {
                Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                centerOnMyLocation();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (giroscopio != null) {
            gestorSensores.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (magnetometro != null) {
            gestorSensores.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        gestorSensores.unregisterListener(this);
    }
}