package com.example.decaminoacasa;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.decaminoacasa.DB.Clases.Usuario;
import com.example.decaminoacasa.DB.Modelo.UsuarioDB;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Pantalla de inicio de sesión de la aplicación, encargada de autenticar la informacion
 * del usuario en la base de datos de Firebase / SQLite y redirigir según su rol.
 */
public class Inicio_De_Sesion extends AppCompatActivity {

    private UsuarioDB usuarioDB;

    /**
     * Se ejecuta al crear la activity, configurando la interfaz visual, la bandera de seguridad contra capturas,
     * y los eventos para validar el acceso o volver a la pantalla anterior.
     *
     * @param savedInstanceState Estado guardado anterior de la activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inicio_de_sesion);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioDB = new UsuarioDB(this);

        EditText etUsername = findViewById(R.id.et_login_username);
        EditText etPassword = findViewById(R.id.et_login_password);

        Button btnBack = findViewById(R.id.btn_login_back);
        btnBack.setOnClickListener(v -> finish());

        Button btnSubmit = findViewById(R.id.btn_login_submit);
        btnSubmit.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(Inicio_De_Sesion.this, "Por favor ingresa un usuario y una contraseña", Toast.LENGTH_SHORT).show();
            } else {
                String email = username.toLowerCase().replaceAll("\\s+", "") + "@decaminoacasa.com";

                FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(Inicio_De_Sesion.this, "Bienvenido (Firebase)", Toast.LENGTH_SHORT).show();
                                Usuario u = usuarioDB.obtenerUsuarioPorNombre(username);
                                if (u != null && "admin".equalsIgnoreCase(u.getRol())) {
                                    Intent intent = new Intent(Inicio_De_Sesion.this, AdminActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    Intent intent = new Intent(Inicio_De_Sesion.this, Pantalla_inicio.class);
                                    intent.putExtra("username", username);
                                    startActivity(intent);
                                    finish();
                                }
                            } else {
                                String errorMsg = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                                Log.e("FIREBASE_TEST", "Error de login en Firebase: " + errorMsg, task.getException());

                                // Fallback a SQLite local
                                if (usuarioDB.validarUsuario(username, password)) {
                                    Toast.makeText(Inicio_De_Sesion.this, "Bienvenido (Modo Local SQLite)", Toast.LENGTH_SHORT).show();
                                    Usuario u = usuarioDB.obtenerUsuarioPorNombre(username);
                                    if (u != null && "admin".equalsIgnoreCase(u.getRol())) {
                                        Intent intent = new Intent(Inicio_De_Sesion.this, AdminActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Intent intent = new Intent(Inicio_De_Sesion.this, Pantalla_inicio.class);
                                        intent.putExtra("username", username);
                                        startActivity(intent);
                                        finish();
                                    }
                                } else {
                                    Toast.makeText(Inicio_De_Sesion.this, "Usuario o contraseña incorrecta: " + errorMsg, Toast.LENGTH_LONG).show();
                                }
                            }
                        });
            }
        });
    }
}