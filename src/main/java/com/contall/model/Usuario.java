package com.contall.model;

import java.sql.Timestamp;

/**
 * Modelo que representa un usuario del sistema ContALL.
 * Incluye datos personales, credenciales y estado de aprobación.
 */
public class Usuario {
    private int id;
    private String nombreCompleto;
    private String correo;
    private String passwordHash;
    private String telefono;
    private String empresa;
    private int rolId;
    private String rolNombre; // Campo auxiliar para el nombre del rol
    private String codigoVerificacion;
    private boolean aprobado;
    private boolean activo;
    private Timestamp fechaRegistro;
    private Timestamp ultimoAcceso;

    // ==================== Constructores ====================

    public Usuario() {}

    public Usuario(String nombreCompleto, String correo, String passwordHash,
                   String telefono, String empresa) {
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.telefono = telefono;
        this.empresa = empresa;
        this.rolId = 2; // OPERADOR por defecto
        this.aprobado = false;
        this.activo = true;
    }

    // ==================== Getters y Setters ====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }

    public int getRolId() { return rolId; }
    public void setRolId(int rolId) { this.rolId = rolId; }

    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }

    public String getCodigoVerificacion() { return codigoVerificacion; }
    public void setCodigoVerificacion(String codigoVerificacion) { this.codigoVerificacion = codigoVerificacion; }

    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean aprobado) { this.aprobado = aprobado; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public Timestamp getUltimoAcceso() { return ultimoAcceso; }
    public void setUltimoAcceso(Timestamp ultimoAcceso) { this.ultimoAcceso = ultimoAcceso; }

    /**
     * Verifica si el usuario tiene rol de administrador.
     */
    public boolean esAdmin() {
        return this.rolId == 1;
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nombre='" + nombreCompleto + "', correo='" + correo + "'}";
    }
}
