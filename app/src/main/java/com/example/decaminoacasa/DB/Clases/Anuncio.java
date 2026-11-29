package com.example.decaminoacasa.DB.Clases;

import java.io.Serializable;

public class Anuncio implements Serializable {
    private int id;
    private String usuarioId;
    private String mascotaIds;
    private String hora;
    private String estado;
    private int cantidadMascotas;

    public Anuncio(int id, String usuarioId, String mascotaIds, String hora, String estado, int cantidadMascotas) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.mascotaIds = mascotaIds;
        this.hora = hora;
        this.estado = estado;
        this.cantidadMascotas = cantidadMascotas;
    }

    public Anuncio(String usuarioId, String mascotaIds, String hora, int cantidadMascotas) {
        this.usuarioId = usuarioId;
        this.mascotaIds = mascotaIds;
        this.hora = hora;
        this.estado = "activo";
        this.cantidadMascotas = cantidadMascotas;
    }

    public int getId() {
        return id;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public String getMascotaIds() {
        return mascotaIds;
    }

    public int getPrimerMascotaId() {
        try {
            if (mascotaIds != null && !mascotaIds.isEmpty()) {
                String[] parts = mascotaIds.split(",");
                return Integer.parseInt(parts[0].trim());
            }
        } catch (Exception ignored) {}
        return 0;
    }

    public String getHora() {
        return hora;
    }

    public String getEstado() {
        return estado;
    }

    public int getCantidadMascotas() {
        return cantidadMascotas;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
