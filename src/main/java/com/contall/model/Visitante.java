package com.contall.model;

import java.sql.Timestamp;

/**
 * Modelo que representa un visitante registrado en el sistema.
 * Almacena datos de identificación y motivo de visita.
 */
public class Visitante {
    private int id;
    private String nombre;
    private String documento;
    private String personaVisitar;
    private String motivo;
    private int usuarioRegistroId;
    private String usuarioRegistroNombre; // Campo auxiliar
    private Timestamp fechaRegistro;

    // ==================== Constructores ====================

    public Visitante() {}

    public Visitante(String nombre, String documento, String personaVisitar,
                     String motivo, int usuarioRegistroId) {
        this.nombre = nombre;
        this.documento = documento;
        this.personaVisitar = personaVisitar;
        this.motivo = motivo;
        this.usuarioRegistroId = usuarioRegistroId;
    }

    // ==================== Getters y Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getPersonaVisitar() { return personaVisitar; }
    public void setPersonaVisitar(String personaVisitar) { this.personaVisitar = personaVisitar; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public int getUsuarioRegistroId() { return usuarioRegistroId; }
    public void setUsuarioRegistroId(int usuarioRegistroId) { this.usuarioRegistroId = usuarioRegistroId; }

    public String getUsuarioRegistroNombre() { return usuarioRegistroNombre; }
    public void setUsuarioRegistroNombre(String usuarioRegistroNombre) { this.usuarioRegistroNombre = usuarioRegistroNombre; }

    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    @Override
    public String toString() {
        return "Visitante{id=" + id + ", nombre='" + nombre + "', documento='" + documento + "'}";
    }
}
