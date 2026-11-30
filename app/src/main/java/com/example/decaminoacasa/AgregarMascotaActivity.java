package com.example.decaminoacasa;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.decaminoacasa.DB.Clases.Anuncio;
import com.example.decaminoacasa.DB.Clases.Mascota;
import com.example.decaminoacasa.DB.Modelo.AnuncioDB;
import com.example.decaminoacasa.DB.Modelo.MascotaDB;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class AgregarMascotaActivity extends AppCompatActivity {

    private FusedLocationProviderClient fusedLocationClient;
    private EditText etLocation;
    private EditText etName, etColor, etRaza, etInfo;
    private CheckBox cbCollar;
    private TextView tvPetsCount;
    private WebView wvMapPicker;
    private ImageView ivPetPhoto;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private String username;

    private double currentLat = -20.2141;
    private double currentLng = -70.1522;
    private String currentPhotoBase64 = "";

    private final List<Mascota> mascotasTemp = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar_mascota);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        username = getIntent().getStringExtra("username");
        if (username == null) username = "joaquin";

        etName = findViewById(R.id.et_pet_name);
        etColor = findViewById(R.id.et_pet_color);
        etRaza = findViewById(R.id.et_pet_raza);
        cbCollar = findViewById(R.id.cb_pet_collar);
        etInfo = findViewById(R.id.et_pet_info);
        etLocation = findViewById(R.id.et_pet_location);
        tvPetsCount = findViewById(R.id.tv_pets_count);
        wvMapPicker = findViewById(R.id.wv_map_picker);
        ivPetPhoto = findViewById(R.id.iv_pet_photo);
        Button btnSelectPhoto = findViewById(R.id.btn_select_photo);

        ActivityResultLauncher<PickVisualMediaRequest> pickMedia = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        procesarUriImagen(uri);
                    }
                }
        );

        btnSelectPhoto.setOnClickListener(v -> pickMedia.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()
        ));

        wvMapPicker.getSettings().setJavaScriptEnabled(true);
        wvMapPicker.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url != null && url.startsWith("latlng://")) {
                    try {
                        String coords = url.replace("latlng://", "");
                        String[] parts = coords.split(",");
                        currentLat = Double.parseDouble(parts[0]);
                        currentLng = Double.parseDouble(parts[1]);
                        String locStr = String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f (Mapa)", currentLat, currentLng);
                        etLocation.setText(locStr);
                        Toast.makeText(AgregarMascotaActivity.this, "¡Ubicación fijada en el mapa!", Toast.LENGTH_SHORT).show();
                    } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        verificarYObtenerUbicacion();

        Button btnAddAnother = findViewById(R.id.btn_add_another_pet);
        Button btnSaveAnnouncement = findViewById(R.id.btn_save_announcement);
        Button btnCancel = findViewById(R.id.btn_cancel_pet);

        btnCancel.setOnClickListener(v -> finish());

        btnAddAnother.setOnClickListener(v -> {
            if (agregarMascotaTemporal()) {
                Toast.makeText(this, "Mascota añadida. Puedes agregar otra.", Toast.LENGTH_SHORT).show();
                limpiarCamposMascota();
            }
        });

        btnSaveAnnouncement.setOnClickListener(v -> {
            boolean camposConDatos = !etName.getText().toString().trim().isEmpty() ||
                                    !etColor.getText().toString().trim().isEmpty() ||
                                    !etRaza.getText().toString().trim().isEmpty();
            if (camposConDatos) {
                agregarMascotaTemporal();
            }

            if (mascotasTemp.isEmpty()) {
                Toast.makeText(this, "Debes agregar al menos una mascota al anuncio", Toast.LENGTH_SHORT).show();
                return;
            }

            MascotaDB mascotaDB = new MascotaDB(this);
            AnuncioDB anuncioDB = new AnuncioDB(this);

            List<Long> idsMascotas = new ArrayList<>();
            for (Mascota m : mascotasTemp) {
                long mId = mascotaDB.insertarMascota(m);
                if (mId != -1) {
                    idsMascotas.add(mId);
                }
            }

            if (!idsMascotas.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < idsMascotas.size(); i++) {
                    sb.append(idsMascotas.get(i));
                    if (i < idsMascotas.size() - 1) {
                        sb.append(",");
                    }
                }
                String mascotaIdsStr = sb.toString();
                anuncioDB.insertarAnuncio(username, mascotaIdsStr, mascotasTemp.size());

                try {
                    DatabaseReference anunciosRef = FirebaseDatabase.getInstance("https://decaminoacasa-85b1f-default-rtdb.firebaseio.com")
                            .getReference("anuncios");
                    String anuncioKey = anunciosRef.push().getKey();
                    if (anuncioKey != null) {
                        String horaActual = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                        Anuncio anuncioCloud = new Anuncio(username, mascotaIdsStr, horaActual, mascotasTemp.size());
                        anunciosRef.child(anuncioKey).setValue(anuncioCloud);
                    }
                } catch (Exception e) {
                    Log.e("FIREBASE_TEST", "Error al subir anuncio a Firebase: " + e.getMessage(), e);
                }

                Toast.makeText(this, "¡Anuncio publicado con éxito (" + mascotasTemp.size() + " mascotas)!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error al publicar el anuncio", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void procesarUriImagen(Uri uri) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (inputStream != null) inputStream.close();

                if (bitmap != null) {
                    int maxWidth = 600;
                    int maxHeight = 600;
                    int width = bitmap.getWidth();
                    int height = bitmap.getHeight();

                    if (width > maxWidth || height > maxHeight) {
                        float ratio = Math.min((float) maxWidth / width, (float) maxHeight / height);
                        width = Math.round(width * ratio);
                        height = Math.round(height * ratio);
                        bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
                    }

                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 65, baos);
                    byte[] bytes = baos.toByteArray();
                    currentPhotoBase64 = Base64.encodeToString(bytes, Base64.DEFAULT);

                    Bitmap finalBitmap = bitmap;
                    runOnUiThread(() -> {
                        ivPetPhoto.setImageBitmap(finalBitmap);
                        Toast.makeText(this, "Foto cargada y comprimida correctamente", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al procesar la imagen", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private boolean agregarMascotaTemporal() {
        String name = etName.getText().toString().trim();
        String color = etColor.getText().toString().trim();
        String raza = etRaza.getText().toString().trim();
        String collar = cbCollar.isChecked() ? "Sí" : "No";
        String info = etInfo.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (name.isEmpty() || color.isEmpty() || raza.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Completa nombre, color, raza y ubicación", Toast.LENGTH_SHORT).show();
            return false;
        }

        Mascota mascota = new Mascota(name, color, raza, collar, info, location, username, currentPhotoBase64);
        mascotasTemp.add(mascota);
        tvPetsCount.setText("Mascotas añadidas a este anuncio: " + mascotasTemp.size());
        return true;
    }

    private void limpiarCamposMascota() {
        etName.setText("");
        etColor.setText("");
        etRaza.setText("");
        cbCollar.setChecked(false);
        etInfo.setText("");
        currentPhotoBase64 = "";
        ivPetPhoto.setImageResource(android.R.drawable.ic_menu_camera);
        etName.requestFocus();
    }

    private void verificarYObtenerUbicacion() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            obtenerCoordenadasGps();
        }
    }

    private void obtenerCoordenadasGps() {
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        currentLat = location.getLatitude();
                        currentLng = location.getLongitude();
                        String gpsStr = String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f (GPS)", currentLat, currentLng);
                        etLocation.setText(gpsStr);
                        loadPickerMap(currentLat, currentLng);
                        Toast.makeText(this, "¡Ubicación GPS obtenida!", Toast.LENGTH_SHORT).show();
                    } else {
                        fusedLocationClient.getLastLocation().addOnSuccessListener(this, lastLoc -> {
                            if (lastLoc != null) {
                                currentLat = lastLoc.getLatitude();
                                currentLng = lastLoc.getLongitude();
                            }
                            String gpsStr = String.format(Locale.getDefault(), "Lat: %.4f, Lng: %.4f (GPS)", currentLat, currentLng);
                            etLocation.setText(gpsStr);
                            loadPickerMap(currentLat, currentLng);
                        });
                    }
                });
        } catch (SecurityException e) {
            loadPickerMap(currentLat, currentLng);
        }
    }

    private void loadPickerMap(double lat, double lng) {
        String htmlMap = "<!DOCTYPE html><html><head>" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                "<link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />" +
                "<script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>" +
                "<style>html, body, #map { height: 100%; margin: 0; padding: 0; }</style>" +
                "</head><body><div id=\"map\"></div><script>" +
                "var map = L.map('map').setView([" + lat + ", " + lng + "], 15);" +
                "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map);" +
                "var marker = L.marker([" + lat + ", " + lng + "], {draggable: true}).addTo(map);" +
                "map.on('click', function(e) {" +
                "  marker.setLatLng(e.latlng);" +
                "  window.location.href = 'latlng://' + e.latlng.lat + ',' + e.latlng.lng;" +
                "});" +
                "marker.on('dragend', function(e) {" +
                "  var pos = marker.getLatLng();" +
                "  window.location.href = 'latlng://' + pos.lat + ',' + pos.lng;" +
                "});" +
                "</script></body></html>";
                wvMapPicker.loadDataWithBaseURL(null, htmlMap, "text/html", "UTF-8", null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        String[] requiredPermissions = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION};
        super.onRequestPermissionsResult(requestCode, requiredPermissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerCoordenadasGps();
            } else {
                loadPickerMap(currentLat, currentLng);
                Toast.makeText(this, "Usando ubicación por defecto (permiso denegado)", Toast.LENGTH_LONG).show();
            }
        }
    }
}