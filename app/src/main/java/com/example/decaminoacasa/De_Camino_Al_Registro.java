package com.example.decaminoacasa;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.decaminoacasa.DB.Clases.Usuario;
import com.example.decaminoacasa.DB.Modelo.UsuarioDB;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Pantalla encargada del registro de los nuevos usuarios en la aplicación,
 * valida los datos ingresados y los almacena en la base de datos sqlite y Firebase.
 */
public class De_Camino_Al_Registro extends AppCompatActivity {

    private UsuarioDB usuarioDB;

    /**
     * Se ejecuta al crear la activity, configura la interfaz visual, restricciones de seguridad
     * y los eventos de clic para registrar un usuario.
     *
     * @param savedInstanceState Estado guardado anterior de la activity.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_de_camino_al_registro);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioDB = new UsuarioDB(this);

        EditText etName = findViewById(R.id.et_name);
        EditText etPassword = findViewById(R.id.et_password);
        EditText etPhone = findViewById(R.id.et_phone);
        Spinner spinnerRole = findViewById(R.id.spinner_role);

        Button btnBack = findViewById(R.id.btn_register_back);
        btnBack.setOnClickListener(v -> finish());

        Button btnRegister = findViewById(R.id.btn_register);
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String selectedRoleText = spinnerRole.getSelectedItem().toString();
            String rol = selectedRoleText.toLowerCase().contains("administrador") ? "admin" : "user";

            if (name.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                Toast.makeText(De_Camino_Al_Registro.this, "completar todos los campos", Toast.LENGTH_SHORT).show();
            } else {
                String email = name.toLowerCase().replaceAll("\\s+", "") + "@decaminoacasa.com";

                FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                String uid = task.getResult().getUser().getUid();

                                DatabaseReference ref = FirebaseDatabase.getInstance("https://decaminoacasa-85b1f-default-rtdb.firebaseio.com")
                                        .getReference("usuarios").child(uid);

                                Usuario usuarioCloud = new Usuario(name, phone, "", rol);
                                ref.setValue(usuarioCloud).addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        Log.e("FIREBASE_TEST", "Usuario guardado en Realtime Database con éxito");
                                    } else {
                                        Log.e("FIREBASE_TEST", "Error al guardar en Realtime Database: " + dbTask.getException().getMessage(), dbTask.getException());
                                    }
                                });

                                Usuario usuarioLocal = new Usuario(name, phone, password, rol);
                                usuarioDB.insertarUsuario(usuarioLocal);

                                Toast.makeText(De_Camino_Al_Registro.this, "Registro completado con éxito", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(De_Camino_Al_Registro.this, MainActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                finish();
                            } else {
                                String errorMsg = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                                Log.e("FIREBASE_TEST", "Error de registro en Firebase: " + errorMsg, task.getException());
                                Toast.makeText(De_Camino_Al_Registro.this, "Error de registro: " + errorMsg, Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });
    }
}