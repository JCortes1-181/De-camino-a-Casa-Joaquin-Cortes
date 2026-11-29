package com.example.decaminoacasa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.decaminoacasa.DB.Clases.Anuncio;
import com.example.decaminoacasa.DB.Clases.Mascota;
import com.example.decaminoacasa.DB.Clases.Usuario;
import com.example.decaminoacasa.DB.Modelo.AnuncioDB;
import com.example.decaminoacasa.DB.Modelo.MascotaDB;
import com.example.decaminoacasa.DB.Modelo.UsuarioDB;

import java.util.List;

/**
 * Pantalla de los admin para poder gestionar a los usuarios registrados en la aplicación.
 */
public class AdminActivity extends AppCompatActivity {

    private UsuarioDB usuarioDB;
    private MascotaDB mascotaDB;
    private AnuncioDB anuncioDB;
    private LinearLayout containerUsers;

    /**
     * Se ejecuta al crear la activity, iniciando los componentes visuales,
     * el manejador de la base de datos y cargando la lista de usuarios.
     *
     * @param savedInstanceState Esto es el estado de guardado de la activity previa que estaba en ejecución.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioDB = new UsuarioDB(this);
        mascotaDB = new MascotaDB(this);
        anuncioDB = new AnuncioDB(this);
        containerUsers = findViewById(R.id.container_admin_users);

        Button btnLogout = findViewById(R.id.btn_admin_logout);
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        Button btnViewAllTables = findViewById(R.id.btn_view_all_tables);
        btnViewAllTables.setOnClickListener(v -> {
            CharSequence[] tablas = {"Usuarios", "Mascotas", "Anuncios"};
            new AlertDialog.Builder(this)
                .setTitle("Selecciona la tabla a visualizar")
                .setItems(tablas, (dialog, which) -> {
                    if (which == 0) {
                        mostrarContenidoTablaUsuarios();
                    } else if (which == 1) {
                        mostrarContenidoTablaMascotas();
                    } else if (which == 2) {
                        mostrarContenidoTablaAnuncios();
                    }
                })
                .show();
        });

        cargarUsuarios();
    }

    private void mostrarContenidoTablaUsuarios() {
        List<Usuario> lista = usuarioDB.obtenerTodosLosUsuarios();
        StringBuilder sb = new StringBuilder();
        for (Usuario u : lista) {
            sb.append("ID: ").append(u.getId())
              .append("\nNombre: ").append(u.getNombre())
              .append("\nTeléfono: ").append(u.getTelefono())
              .append("\nRol: ").append(u.getRol())
              .append("\nEstado: ").append(u.getEstado())
              .append("\n-------------------\n");
        }
        if (sb.length() == 0) sb.append("No hay registros en usuarios.");
        mostrarDialogoTabla("Tabla: Usuarios", sb.toString());
    }

    private void mostrarContenidoTablaMascotas() {
        List<Mascota> lista = mascotaDB.obtenerTodasLasMascotas();
        StringBuilder sb = new StringBuilder();
        for (Mascota m : lista) {
            sb.append("ID: ").append(m.getId())
              .append("\nNombre: ").append(m.getNombre())
              .append("\nColor: ").append(m.getColor())
              .append("\nRaza: ").append(m.getRaza())
              .append("\nCollar: ").append(m.getCollar())
              .append("\nGPS: ").append(m.getUbicacionGps())
              .append("\nCreador: ").append(m.getUsuarioCreador())
              .append("\n-------------------\n");
        }
        if (sb.length() == 0) sb.append("No hay registros en mascotas.");
        mostrarDialogoTabla("Tabla: Mascotas", sb.toString());
    }

    private void mostrarContenidoTablaAnuncios() {
        List<Anuncio> lista = anuncioDB.obtenerTodosLosAnuncios();
        StringBuilder sb = new StringBuilder();
        for (Anuncio a : lista) {
            sb.append("ID: ").append(a.getId())
              .append("\nUsuario ID: ").append(a.getUsuarioId())
              .append("\nMascotas IDs: ").append(a.getMascotaIds())
              .append("\nCantidad: ").append(a.getCantidadMascotas())
              .append("\nHora: ").append(a.getHora())
              .append("\nEstado: ").append(a.getEstado())
              .append("\n-------------------\n");
        }
        if (sb.length() == 0) sb.append("No hay registros en anuncios.");
        mostrarDialogoTabla("Tabla: Anuncios", sb.toString());
    }

    private void mostrarDialogoTabla(String titulo, String contenido) {
        new AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(contenido)
            .setPositiveButton("Cerrar", null)
            .show();
    }

    /**
     * Se ejecuta al reanudar la activity, asegurando que la lista de usuarios se mantenga actualizada.
     */
    @Override
    protected void onResume() {
        super.onResume();
        cargarUsuarios();
    }

    /**
     * Carga y muestra todos los usuarios de la base de datos dentro del contenedor principal.
     */
    private void cargarUsuarios() {
        containerUsers.removeAllViews();
        List<Usuario> usuarios = usuarioDB.obtenerTodosLosUsuarios();

        for (Usuario u : usuarios) {
            View card = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, containerUsers, false);
            TextView t1 = card.findViewById(android.R.id.text1);
            TextView t2 = card.findViewById(android.R.id.text2);

            t1.setText(u.getNombre() + " (Rol: " + u.getRol() + ")");
            t2.setText(u.getTelefono() + " | ID: " + u.getId());

            card.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 16);
            card.setLayoutParams(params);
            card.setPadding(20, 20, 20, 20);

            card.setOnClickListener(v -> mostrarDialogoOpciones(u));

            containerUsers.addView(card);
        }
    }

    /**
     * Muestra un cuadro de diálogo con las opciones de gestión para el usuario seleccionado.
     *
     * @param usuario Objeto del tipo {@link Usuario} sobre el cual se realizarán las acciones.
     */
    private void mostrarDialogoOpciones(Usuario usuario) {
        CharSequence[] opciones = {"Actualizar datos", "Borrar usuario", "Cancelar"};
        new AlertDialog.Builder(this)
                .setTitle("Gestionar usuario: " + usuario.getNombre())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoActualizar(usuario);
                    } else if (which == 1) {
                        boolean desactivado = usuarioDB.desactivarUsuario(usuario.getId());
                        if (desactivado) {
                            Toast.makeText(this, "Usuario borrado (desactivado)", Toast.LENGTH_SHORT).show();
                            cargarUsuarios();
                        } else {
                            Toast.makeText(this, "Error al borrar usuario", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .show();
    }

    /**
     * Muestra un cuadro de diálogo con un formulario para modificar los datos de un usuario.
     *
     * @param usuario Objeto del tipo {@link Usuario} el cual sus datos van a ser actualizados.
     */
    private void mostrarDialogoActualizar(Usuario usuario) {
        View view = getLayoutInflater().inflate(R.layout.dialog_actualizar_usuario, null);
        EditText etNombre = view.findViewById(R.id.et_edit_nombre);
        EditText etTelefono = view.findViewById(R.id.et_edit_telefono);
        EditText etPassword = view.findViewById(R.id.et_edit_password);
        Spinner spinnerEditRole = view.findViewById(R.id.spinner_edit_role);

        etNombre.setText(usuario.getNombre());
        etTelefono.setText(usuario.getTelefono());
        etPassword.setText(usuario.getPassword());

        if ("admin".equalsIgnoreCase(usuario.getRol())) {
            spinnerEditRole.setSelection(1);
        } else {
            spinnerEditRole.setSelection(0);
        }

        new AlertDialog.Builder(this)
                .setTitle("Actualizar Usuario")
                .setView(view)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nuevoNombre = etNombre.getText().toString().trim();
                    String nuevoTelefono = etTelefono.getText().toString().trim();
                    String nuevaPass = etPassword.getText().toString().trim();
                    String selectedRoleText = spinnerEditRole.getSelectedItem().toString();
                    String nuevoRol = selectedRoleText.toLowerCase().contains("administrador") ? "admin" : "user";

                    if (nuevoNombre.isEmpty() || nuevoTelefono.isEmpty() || nuevaPass.isEmpty()) {
                        Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                    } else {
                        boolean actualizado = usuarioDB.actualizarUsuario(usuario.getId(), nuevoNombre, nuevoTelefono, nuevaPass, nuevoRol);
                        if (actualizado) {
                            Toast.makeText(this, "Usuario actualizado con éxito", Toast.LENGTH_SHORT).show();
                            cargarUsuarios();
                        } else {
                            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
