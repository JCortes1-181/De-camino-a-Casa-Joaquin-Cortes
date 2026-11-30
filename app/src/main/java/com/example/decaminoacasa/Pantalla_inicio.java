package com.example.decaminoacasa;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.decaminoacasa.DB.Clases.Anuncio;
import com.example.decaminoacasa.DB.Clases.Mascota;
import com.example.decaminoacasa.DB.Modelo.AnuncioDB;
import com.example.decaminoacasa.DB.Modelo.MascotaDB;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class Pantalla_inicio extends AppCompatActivity {

    private MascotaDB mascotaDB;
    private AnuncioDB anuncioDB;
    private String username;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantalla_inicio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        username = getIntent().getStringExtra("username");
        if (username == null) username = "Joaquín";
        String finalUsername = username;

        mascotaDB = new MascotaDB(this);
        anuncioDB = new AnuncioDB(this);

        ImageView ivProfile = findViewById(R.id.iv_profile);
        ivProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Pantalla_inicio.this, Perfil_Usuario.class);
            intent.putExtra("username", finalUsername);
            startActivity(intent);
        });

        etSearch = findViewById(R.id.et_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cargarMascotas(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        ImageButton btnHome = findViewById(R.id.btn_footer_home);
        ImageButton btnAdd = findViewById(R.id.btn_footer_add);

        btnHome.setOnClickListener(v -> {
            etSearch.setText("");
            cargarMascotas("");
            Toast.makeText(this, "Pantalla de inicio", Toast.LENGTH_SHORT).show();
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(Pantalla_inicio.this, AgregarMascotaActivity.class);
            intent.putExtra("username", finalUsername);
            startActivityForResult(intent, 100);
        });

        sincronizarFirebaseConSQLite();
        cargarMascotas("");
    }

    private void sincronizarFirebaseConSQLite() {
        FirebaseDatabase.getInstance("https://decaminoacasa-85b1f-default-rtdb.firebaseio.com")
                .getReference("anuncios")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            AnuncioDB anuncioDBLocal = new AnuncioDB(Pantalla_inicio.this);
                            List<Anuncio> anunciosLocales = anuncioDBLocal.obtenerTodosLosAnuncios();

                            for (DataSnapshot child : snapshot.getChildren()) {
                                Anuncio anuncioCloud = child.getValue(Anuncio.class);
                                if (anuncioCloud != null) {
                                    boolean existe = false;
                                    for (Anuncio local : anunciosLocales) {
                                        if (local.getUsuarioId() != null && local.getUsuarioId().equalsIgnoreCase(anuncioCloud.getUsuarioId()) &&
                                                local.getHora() != null && local.getHora().equalsIgnoreCase(anuncioCloud.getHora())) {
                                            existe = true;
                                            break;
                                        }
                                    }
                                    if (!existe) {
                                        anuncioDBLocal.insertarAnuncio(anuncioCloud.getUsuarioId(), anuncioCloud.getMascotaIds(), anuncioCloud.getCantidadMascotas());
                                    }
                                }
                            }
                            runOnUiThread(() -> cargarMascotas(""));
                        });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarMascotas(etSearch != null ? etSearch.getText().toString() : "");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            sincronizarFirebaseConSQLite();
        }
    }

    private void cargarMascotas(String query) {
        LinearLayout container = findViewById(R.id.container_pets);
        container.removeAllViews();

        List<Anuncio> anuncios = anuncioDB.obtenerAnunciosActivos();
        for (Anuncio anuncio : anuncios) {
            Mascota mascota = mascotaDB.obtenerMascotaPorId(anuncio.getPrimerMascotaId());
            if (mascota == null) continue;

            if (query != null && !query.trim().isEmpty()) {
                String q = query.toLowerCase(Locale.getDefault());
                boolean matches = mascota.getNombre().toLowerCase(Locale.getDefault()).contains(q);
                if (!matches) continue;
            }

            View card = getLayoutInflater().inflate(R.layout.item_mascota_card, container, false);
            ImageView ivCardPhoto = card.findViewById(R.id.iv_card_photo);
            TextView tvName = card.findViewById(R.id.tv_card_name);
            TextView tvColor = card.findViewById(R.id.tv_card_color);
            TextView tvLocation = card.findViewById(R.id.tv_card_location);
            TextView tvCreator = card.findViewById(R.id.tv_card_creator);
            Button btnDeleteAd = card.findViewById(R.id.btn_delete_ad);

            if (mascota.getFotoBase64() != null && !mascota.getFotoBase64().trim().isEmpty()) {
                try {
                    byte[] decodedBytes = Base64.decode(mascota.getFotoBase64(), Base64.DEFAULT);
                    Bitmap bmp = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    if (bmp != null) {
                        ivCardPhoto.setImageBitmap(bmp);
                    } else {
                        ivCardPhoto.setImageResource(R.drawable.ic_map_pin_dog);
                    }
                } catch (Exception e) {
                    ivCardPhoto.setImageResource(R.drawable.ic_map_pin_dog);
                }
            } else {
                ivCardPhoto.setImageResource(R.drawable.ic_map_pin_dog);
            }

            if (anuncio.getCantidadMascotas() > 1) {
                tvName.setText("🐾 " + mascota.getNombre() + " (+" + (anuncio.getCantidadMascotas() - 1) + " más)");
            } else {
                tvName.setText("🐾 " + mascota.getNombre());
            }

            tvColor.setText(mascota.getColor());
            tvLocation.setText("📍 " + mascota.getUbicacionGps() + " (" + anuncio.getHora() + ")");
            tvCreator.setText("👤 Publicado por: " + mascota.getUsuarioCreador());

            card.setOnClickListener(v -> {
                Intent intent = new Intent(Pantalla_inicio.this, DetalleMascotaActivity.class);
                intent.putExtra("anuncio", anuncio);
                intent.putExtra("username", username);
                startActivity(intent);
            });

            boolean isCreator = username.equalsIgnoreCase(mascota.getUsuarioCreador()) || username.equalsIgnoreCase(anuncio.getUsuarioId()) || username.equalsIgnoreCase("admin");
            if (isCreator) {
                btnDeleteAd.setVisibility(View.VISIBLE);
                btnDeleteAd.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                        .setTitle("Quitar Aviso")
                        .setMessage("¿Deseas quitar este anuncio de mascota?")
                        .setPositiveButton("Sí, quitar", (dialog, which) -> {
                            boolean des = anuncioDB.desactivarAnuncio(anuncio.getId());
                            if (des) {
                                Toast.makeText(this, "Anuncio quitado con éxito", Toast.LENGTH_SHORT).show();
                                String currentQuery = etSearch != null ? etSearch.getText().toString() : "";
                                cargarMascotas(currentQuery);
                            } else {
                                Toast.makeText(this, "Error al quitar el anuncio", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                });
            } else {
                btnDeleteAd.setVisibility(View.GONE);
            }

            container.addView(card);
        }
    }
}