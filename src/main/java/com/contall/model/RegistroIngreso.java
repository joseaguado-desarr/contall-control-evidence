package com.contall.model;

import java.sql.Timestamp;

/**
 * Modelo que representa un registro de ingreso/salida de un visitante.
 * Permite el control de entradas y salidas en tiempo real.
 */
public class RegistroIngreso {
    private int id;
    private int visitanteId;
    private int usuarioId;
    private Timestamp fechaEntrada;
    private Timestamp fechaSalida;
    private String observaciones;
    private String estado; // DENTRO o FUERA

    // Campos auxiliares para mostrar en vistas
    private String visitanteNombre;
    private String visitanteDocumento;
    private String personaVisitar;
    private String usuarioNombre;

    // ==================== Constructores ====================

    public RegistroIngreso() {}

    public RegistroIngreso(int visitanteId, int usuarioId, String observaciones) {
        this.visitanteId = visitanteId;
        this.usuarioId = usuarioId;
        this.observaciones = observaciones;
        this.estado = "DENTRO";
    }

    // ==================== Getters y Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVisitanteId() { return visitanteId; }
    public void setVisitanteId(int visitanteId) { this.visitanteId = visitanteId; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public Timestamp getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(Timestamp fechaEntrada) { this.fechaEntrada = fechaEntrada; }

    public Timestamp getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(Timestamp fechaSalida) { this.fechaSalida = fechaSalida; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getVisitanteNombre() { return visitanteNombre; }
    public void setVisitanteNombre(String visitanteNombre) { this.visitanteNombre = visitanteNombre; }

    public String getVisitanteDocumento() { return visitanteDocumento; }
    public void setVisitanteDocumento(String visitanteDocumento) { this.visitanteDocumento = visitanteDocumento; }

    public String getPersonaVisitar() { return personaVisitar; }
    public void setPersonaVisitar(String personaVisitar) { this.personaVisitar = personaVisitar; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    /**
     * Verifica si el visitante aún está dentro del recinto.
     */
    public boolean estaDentro() {
        return "DENTRO".equals(this.estado);
    }

    @Override
    public String toString() {
        return "RegistroIngreso{id=" + id + ", visitanteId=" + visitanteId + ", estado='" + estado + "'}";
    }
}
