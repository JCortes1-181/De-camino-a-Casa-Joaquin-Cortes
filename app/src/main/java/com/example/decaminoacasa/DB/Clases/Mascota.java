package com.example.decaminoacasa.DB.Clases;

import java.io.Serializable;

/**
 * Damos la informacio de la mascota perdida en la app.
 */
public class Mascota implements Serializable {
    private int id;
    private String nombre;
    private String color;
    private String raza;
    private String collar;
    private String informacion;
    private String ubicacionGps;
    private String usuarioCreador;
    private String fotoBase64;

    /**
     * Constructor vacío público requerido para serialización / Firebase.
     */
    public Mascota() {
    }

    /**
     * Constructor completo para mascotas recuperadas de la base de datos.
     */
    public Mascota(int id, String nombre, String color, String raza, String collar, String informacion, String ubicacionGps, String usuarioCreador, String fotoBase64) {
        this.id = id;
        this.nombre = nombre;
        this.color = color;
        this.raza = raza;
        this.collar = collar;
        this.informacion = informacion;
        this.ubicacionGps = ubicacionGps;
        this.usuarioCreador = usuarioCreador;
        this.fotoBase64 = fotoBase64;
    }

    /**
     * Constructor antiguo sin foto (compatibilidad).
     */
    public Mascota(int id, String nombre, String color, String raza, String collar, String informacion, String ubicacionGps, String usuarioCreador) {
        this.id = id;
        this.nombre = nombre;
        this.color = color;
        this.raza = raza;
        this.collar = collar;
        this.informacion = informacion;
        this.ubicacionGps = ubicacionGps;
        this.usuarioCreador = usuarioCreador;
        this.fotoBase64 = "";
    }

    /**
     * Constructor para registrar una nueva mascota.
     */
    public Mascota(String nombre, String color, String raza, String collar, String informacion, String ubicacionGps, String usuarioCreador, String fotoBase64) {
        this.nombre = nombre;
        this.color = color;
        this.raza = raza;
        this.collar = collar;
        this.informacion = informacion;
        this.ubicacionGps = ubicacionGps;
        this.usuarioCreador = usuarioCreador;
        this.fotoBase64 = fotoBase64;
    }

    /** @return id único que tiene la mascota. */
    public int getId() {
        return id;
    }

    /** @return el nombre de la mascota. */
    public String getNombre() {
        return nombre;
    }

    /** @return el color de la mascota. */
    public String getColor() {
        return color;
    }

    /** @return la raza de la mascota. */
    public String getRaza() {
        return raza;
    }

    /** @return si tiene collar o no. */
    public String getCollar() {
        return collar;
    }

    /** @return nos da la información adicional que pusimos en el reporte. */
    public String getInformacion() {
        return informacion;
    }

    /** @return nos da las coordenadas del gps registradas. */
    public String getUbicacionGps() {
        return ubicacionGps;
    }

    /** @return nos dice el usuario que creó el reporte. */
    public String getUsuarioCreador() {
        return usuarioCreador;
    }

    public String getFotoBase64() {
        return fotoBase64;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public void setCollar(String collar) {
        this.collar = collar;
    }

    public void setInformacion(String informacion) {
        this.informacion = informacion;
    }

    public void setUbicacionGps(String ubicacionGps) {
        this.ubicacionGps = ubicacionGps;
    }

    public void setUsuarioCreador(String usuarioCreador) {
        this.usuarioCreador = usuarioCreador;
    }

    public void setFotoBase64(String fotoBase64) {
        this.fotoBase64 = fotoBase64;
    }
}
