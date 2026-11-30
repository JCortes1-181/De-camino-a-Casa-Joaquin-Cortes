package com.example.decaminoacasa.DB.Modelo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.decaminoacasa.DB.DBContract;
import com.example.decaminoacasa.DB.DBconexion;
import com.example.decaminoacasa.DB.Clases.Mascota;

import java.util.ArrayList;
import java.util.List;

public class MascotaDB {
    private final DBconexion dbconexion;

    public MascotaDB(Context context) {
        dbconexion = new DBconexion(context);
    }

    public long insertarMascota(Mascota mascota) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBconexion.COLUMN_MASCOTA_NOMBRE, mascota.getNombre());
        values.put(DBconexion.COLUMN_MASCOTA_COLOR, mascota.getColor());
        values.put(DBconexion.COLUMN_MASCOTA_RAZA, mascota.getRaza());
        values.put(DBconexion.COLUMN_MASCOTA_COLLAR, mascota.getCollar());
        values.put(DBconexion.COLUMN_MASCOTA_INFO, mascota.getInformacion());
        values.put(DBconexion.COLUMN_MASCOTA_GPS, mascota.getUbicacionGps());
        values.put(DBconexion.COLUMN_MASCOTA_CREADOR, mascota.getUsuarioCreador());
        values.put(DBconexion.COLUMN_MASCOTA_FOTO, mascota.getFotoBase64());

        long result = db.insert(DBconexion.TABLE_MASCOTAS, null, values);
        db.close();
        return result;
    }

    public Mascota obtenerMascotaPorId(int id) {
        SQLiteDatabase db = dbconexion.getReadableDatabase();
        String selection = DBconexion.COLUMN_MASCOTA_ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        Cursor cursor = db.query(DBconexion.TABLE_MASCOTAS, null, selection, selectionArgs, null, null, null);

        Mascota mascota = null;
        if (cursor != null && cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_ID);
            int nombreIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_NOMBRE);
            int colorIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_COLOR);
            int razaIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_RAZA);
            int collarIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_COLLAR);
            int infoIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_INFO);
            int gpsIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_GPS);
            int creadorIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_CREADOR);
            int fotoIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_FOTO);

            int petId = idIndex != -1 ? cursor.getInt(idIndex) : 0;
            String nom = nombreIndex != -1 ? cursor.getString(nombreIndex) : "";
            String color = colorIndex != -1 ? cursor.getString(colorIndex) : "";
            String raza = razaIndex != -1 ? cursor.getString(razaIndex) : "";
            String collar = collarIndex != -1 ? cursor.getString(collarIndex) : "";
            String info = infoIndex != -1 ? cursor.getString(infoIndex) : "";
            String gps = gpsIndex != -1 ? cursor.getString(gpsIndex) : "";
            String creador = creadorIndex != -1 ? cursor.getString(creadorIndex) : "";
            String foto = fotoIndex != -1 ? cursor.getString(fotoIndex) : "";

            mascota = new Mascota(petId, nom, color, raza, collar, info, gps, creador, foto);
            cursor.close();
        }
        db.close();
        return mascota;
    }

    public List<Mascota> obtenerTodasLasMascotas() {
        List<Mascota> lista = new ArrayList<>();
        SQLiteDatabase db = dbconexion.getReadableDatabase();
        Cursor cursor = db.query(DBconexion.TABLE_MASCOTAS, null, null, null, null, null, "id DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_ID);
                int nombreIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_NOMBRE);
                int colorIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_COLOR);
                int razaIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_RAZA);
                int collarIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_COLLAR);
                int infoIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_INFO);
                int gpsIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_GPS);
                int creadorIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_CREADOR);
                int fotoIndex = cursor.getColumnIndex(DBconexion.COLUMN_MASCOTA_FOTO);

                int id = idIndex != -1 ? cursor.getInt(idIndex) : 0;
                String nom = nombreIndex != -1 ? cursor.getString(nombreIndex) : "";
                String color = colorIndex != -1 ? cursor.getString(colorIndex) : "";
                String raza = razaIndex != -1 ? cursor.getString(razaIndex) : "";
                String collar = collarIndex != -1 ? cursor.getString(collarIndex) : "";
                String info = infoIndex != -1 ? cursor.getString(infoIndex) : "";
                String gps = gpsIndex != -1 ? cursor.getString(gpsIndex) : "";
                String creador = creadorIndex != -1 ? cursor.getString(creadorIndex) : "";
                String foto = fotoIndex != -1 ? cursor.getString(fotoIndex) : "";

                lista.add(new Mascota(id, nom, color, raza, collar, info, gps, creador, foto));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return lista;
    }

    public boolean actualizarMascota(int id, String nombre, String color, String raza, String collar, String informacion, String ubicacionGps) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBContract.MascotaEntry.COLUMN_NOMBRE, nombre);
        values.put(DBContract.MascotaEntry.COLUMN_COLOR, color);
        values.put(DBContract.MascotaEntry.COLUMN_RAZA, raza);
        values.put(DBContract.MascotaEntry.COLUMN_COLLAR, collar);
        values.put(DBContract.MascotaEntry.COLUMN_INFO, informacion);
        values.put(DBContract.MascotaEntry.COLUMN_GPS, ubicacionGps);

        String selection = DBContract.MascotaEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        int rows = db.update(DBContract.MascotaEntry.TABLE_NAME, values, selection, selectionArgs);
        db.close();
        return rows > 0;
    }

    public boolean eliminarMascota(int id) {
        SQLiteDatabase db = dbconexion.getWritableDatabase();
        String selection = DBContract.MascotaEntry._ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};

        int rows = db.delete(DBContract.MascotaEntry.TABLE_NAME, selection, selectionArgs);
        db.close();
        return rows > 0;
    }
}
