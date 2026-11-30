package com.example.decaminoacasa;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.decaminoacasa.DB.Clases.Anuncio;
import com.example.decaminoacasa.DB.Clases.Mascota;
import com.example.decaminoacasa.DB.Modelo.MascotaDB;

public class DetalleMascotaActivity extends AppCompatActivity {

    private double currentLat = -33.4489;
    private double currentLng = -70.6693;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_mascota);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btn_detail_back);
        btnBack.setOnClickListener(v -> finish());

        TextView tvGps = findViewById(R.id.tv_detail_gps_text);
        WebView wvMap = findViewById(R.id.wv_detail_map);
        LinearLayout containerPets = findViewById(R.id.container_detalle_mascotas);
        View cardContact = findViewById(R.id.card_contact);
        Button btnCall = findViewById(R.id.btn_detail_call);
        Button btnChat = findViewById(R.id.btn_detail_chat);

        wvMap.getSettings().setJavaScriptEnabled(true);

        String currentUsername = getIntent().getStringExtra("username");
        if (currentUsername == null) currentUsername = "";

        Anuncio anuncio = (Anuncio) getIntent().getSerializableExtra("anuncio");
        boolean esCreador = false;

        if (anuncio != null) {
            if (currentUsername != null && currentUsername.equalsIgnoreCase(anuncio.getUsuarioId())) {
                esCreador = true;
            }

            MascotaDB mascotaDB = new MascotaDB(this);
            String[] ids = anuncio.getMascotaIds().split(",");

            for (String idStr : ids) {
                try {
                    int mId = Integer.parseInt(idStr.trim());
                    Mascota mascota = mascotaDB.obtenerMascotaPorId(mId);
                    if (mascota != null) {
                        if (currentUsername.equalsIgnoreCase(mascota.getUsuarioCreador())) {
                            esCreador = true;
                        }

                        View card = getLayoutInflater().inflate(R.layout.item_detalle_mascota_card, containerPets, false);
                        ImageView ivDetPhoto = card.findViewById(R.id.iv_det_photo);
                        TextView tvName = card.findViewById(R.id.tv_det_name);
                        TextView tvColor = card.findViewById(R.id.tv_det_color);
                        TextView tvRaza = card.findViewById(R.id.tv_det_raza);
                        TextView tvCollar = card.findViewById(R.id.tv_det_collar);
                        TextView tvInfo = card.findViewById(R.id.tv_det_info);

                        if (mascota.getFotoBase64() != null && !mascota.getFotoBase64().trim().isEmpty()) {
                            try {
                                byte[] decodedBytes = Base64.decode(mascota.getFotoBase64(), Base64.DEFAULT);
                                Bitmap bmp = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                                if (bmp != null) {
                                    ivDetPhoto.setImageBitmap(bmp);
                                } else {
                                    ivDetPhoto.setImageResource(R.drawable.ic_map_pin_dog);
                                }
                            } catch (Exception e) {
                                ivDetPhoto.setImageResource(R.drawable.ic_map_pin_dog);
                            }
                        } else {
                            ivDetPhoto.setImageResource(R.drawable.ic_map_pin_dog);
                        }

                        tvName.setText("🐾 " + mascota.getNombre());
                        tvColor.setText("Color: " + mascota.getColor());
                        tvRaza.setText("Raza: " + mascota.getRaza());
                        tvCollar.setText("Collar: " + mascota.getCollar());
                        tvInfo.setText(mascota.getInformacion());

                        containerPets.addView(card);

                        if (currentLat == -33.4489 && mascota.getUbicacionGps() != null) {
                            tvGps.setText(mascota.getUbicacionGps());
                            try {
                                String loc = mascota.getUbicacionGps();
                                if (loc.contains("Lat:") && loc.contains("Lng:")) {
                                    String[] parts = loc.split(",");
                                    if (parts.length >= 2) {
                                        String latStr = parts[0].replace("Lat:", "").trim();
                                        currentLat = Double.parseDouble(latStr);

                                        String lngPartFull = parts[1].replace("Lng:", "").trim();
                                        String lngStr = lngPartFull.split(" ")[0].trim();
                                        currentLng = Double.parseDouble(lngStr);
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        // Hide contact card if current user created the announcement
        if (esCreador) {
            cardContact.setVisibility(View.GONE);
        } else {
            cardContact.setVisibility(View.VISIBLE);
            btnCall.setOnClickListener(v -> Toast.makeText(this, "Esto llamaria al creador del anuncio", Toast.LENGTH_SHORT).show());
            btnChat.setOnClickListener(v -> Toast.makeText(this, "Esto abriria el chat con el creador del anuncio", Toast.LENGTH_SHORT).show());
        }

        loadMapInWebView(wvMap, currentLat, currentLng);
    }

    private void loadMapInWebView(WebView wv, double lat, double lng) {
        String htmlMap = "<!DOCTYPE html><html><head>" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">" +
                "<link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />" +
                "<script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>" +
                "<style>html, body, #map { height: 100%; margin: 0; padding: 0; }</style>" +
                "</head><body><div id=\"map\"></div><script>" +
                "var map = L.map('map').setView([" + lat + ", " + lng + "], 15);" +
                "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map);" +
                "L.marker([" + lat + ", " + lng + "]).addTo(map).bindPopup('Ubicación del anuncio').openPopup();" +
                "</script></body></html>";
        wv.loadDataWithBaseURL(null, htmlMap, "text/html", "UTF-8", null);
    }
}