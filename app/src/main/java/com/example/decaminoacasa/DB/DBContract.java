package com.example.decaminoacasa.DB;

import android.provider.BaseColumns;

/**
 * Clase Contrato que define la estructura de las tablas de la base de datos SQLite
 * implementando BaseColumns para cumplir con los estándares de Android.
 */
public final class DBContract {

    private DBContract() {}

    /**
     * Estructura de la tabla Usuarios.
     */
    public static class UsuarioEntry implements BaseColumns {
        public static final String TABLE_NAME = "usuarios";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_TELEFONO = "telefono";
        public static final String COLUMN_PASSWORD = "password";
        public static final String COLUMN_ROL = "rol";
        public static final String COLUMN_ESTADO = "estado";
    }

    /**
     * Estructura de la tabla Mascotas.
     */
    public static class MascotaEntry implements BaseColumns {
        public static final String TABLE_NAME = "mascotas";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_COLOR = "color";
        public static final String COLUMN_RAZA = "raza";
        public static final String COLUMN_COLLAR = "collar";
        public static final String COLUMN_INFO = "informacion";
        public static final String COLUMN_GPS = "ubicacion_gps";
        public static final String COLUMN_CREADOR = "usuario_creador";
        public static final String COLUMN_FOTO = "foto_base64";
    }

    /**
     * Estructura de la tabla Anuncios.
     */
    public static class AnuncioEntry implements BaseColumns {
        public static final String TABLE_NAME = "anuncios";
        public static final String COLUMN_USUARIO_ID = "usuario_id";
        public static final String COLUMN_MASCOTA_IDS = "mascota_ids";
        public static final String COLUMN_HORA = "hora";
        public static final String COLUMN_ESTADO = "estado";
        public static final String COLUMN_CANTIDAD_MASCOTAS = "cantidad_mascotas";
    }
}
