package com.example.decaminoacasa.DB.Modelo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.decaminoacasa.DB.Clases.Anuncio;
import com.example.decaminoacasa.DB.DBContract;
import com.example.decaminoacasa.DB.DBconexion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AnuncioDB {
    private final DBconexion dbconexion;

    public AnuncioDB(Context context) {
        dbconexion = new DBconexion(context);
    }

    public boolean insertarAnuncio(String usuarioId, String mascotaIds, int cantidadMascotas) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBconexion.COLUMN_ANUNCIO_USUARIO, usuarioId);
        values.put(DBconexion.COLUMN_ANUNCIO_MASCOTAS_IDS, mascotaIds);

        String horaActual = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        values.put(DBconexion.COLUMN_ANUNCIO_HORA, horaActual);
        values.put(DBconexion.COLUMN_ANUNCIO_ESTADO, "activo");
        values.put(DBconexion.COLUMN_ANUNCIO_CANTIDAD, cantidadMascotas);

        long result = db.insert(DBconexion.TABLE_ANUNCIOS, null, values);
        db.close();
        return result != -1;
    }

    public List<Anuncio> obtenerAnunciosActivos() {
        List<Anuncio> lista = new ArrayList<>();
        SQLiteDatabase db = dbconexion.getReadableDatabase();
        String selection = DBconexion.COLUMN_ANUNCIO_ESTADO + " = ?";
        String[] selectionArgs = {"activo"};
        Cursor cursor = db.query(DBconexion.TABLE_ANUNCIOS, null, selection, selectionArgs, null, null, "id DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_ID);
                int usuarioIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_USUARIO);
                int mascotasIdsIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_MASCOTAS_IDS);
                int horaIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_HORA);
                int estadoIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_ESTADO);
                int cantidadIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_CANTIDAD);

                int id = idIndex != -1 ? cursor.getInt(idIndex) : 0;
                String usuarioId = usuarioIndex != -1 ? cursor.getString(usuarioIndex) : "";
                String mascotaIds = mascotasIdsIndex != -1 ? cursor.getString(mascotasIdsIndex) : "";
                String hora = horaIndex != -1 ? cursor.getString(horaIndex) : "";
                String estado = estadoIndex != -1 ? cursor.getString(estadoIndex) : "activo";
                int cantidad = cantidadIndex != -1 ? cursor.getInt(cantidadIndex) : 1;

                lista.add(new Anuncio(id, usuarioId, mascotaIds, hora, estado, cantidad));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return lista;
    }

    public List<Anuncio> obtenerTodosLosAnuncios() {
        List<Anuncio> lista = new ArrayList<>();
        SQLiteDatabase db = dbconexion.getReadableDatabase();
        Cursor cursor = db.query(DBconexion.TABLE_ANUNCIOS, null, null, null, null, null, "id DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_ID);
                int usuarioIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_USUARIO);
                int mascotasIdsIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_MASCOTAS_IDS);
                int horaIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_HORA);
                int estadoIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_ESTADO);
                int cantidadIndex = cursor.getColumnIndex(DBconexion.COLUMN_ANUNCIO_CANTIDAD);

                int id = idIndex != -1 ? cursor.getInt(idIndex) : 0;
                String usuarioId = usuarioIndex != -1 ? cursor.getString(usuarioIndex) : "";
                String mascotaIds = mascotasIdsIndex != -1 ? cursor.getString(mascotasIdsIndex) : "";
                String hora = horaIndex != -1 ? cursor.getString(horaIndex) : "";
                String estado = estadoIndex != -1 ? cursor.getString(estadoIndex) : "activo";
                int cantidad = cantidadIndex != -1 ? cursor.getInt(cantidadIndex) : 1;

                lista.add(new Anuncio(id, usuarioId, mascotaIds, hora, estado, cantidad));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return lista;
    }

    public boolean desactivarAnuncio(int id) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBconexion.COLUMN_ANUNCIO_ESTADO, "inactivo");

        int rows = db.update(DBconexion.TABLE_ANUNCIOS, values, DBconexion.COLUMN_ANUNCIO_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public boolean actualizarAnuncio(int id, String mascotaIds, int cantidadMascotas) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBContract.AnuncioEntry.COLUMN_MASCOTA_IDS, mascotaIds);
        values.put(DBContract.AnuncioEntry.COLUMN_CANTIDAD_MASCOTAS, cantidadMascotas);

        String selection = DBContract.AnuncioEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        int rows = db.update(DBContract.AnuncioEntry.TABLE_NAME, values, selection, selectionArgs);
        db.close();
        return rows > 0;
    }

    public boolean eliminarAnuncio(int id) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        String selection = DBContract.AnuncioEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        int rows = db.delete(DBContract.AnuncioEntry.TABLE_NAME, selection, selectionArgs);
        db.close();
        return rows > 0;
    }
}
