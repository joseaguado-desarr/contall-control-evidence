package com.contall.model;

/**
 * Modelo que representa un rol del sistema.
 * Los roles determinan los permisos de acceso de cada usuario.
 */
public class Rol {
    private int id;
    private String nombre;
    private String descripcion;

    // ==================== Constructores ====================

    public Rol() {}

    public Rol(int id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // ==================== Getters y Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    @Override
    public String toString() {
        return "Rol{id=" + id + ", nombre='" + nombre + "'}";
    }
}
