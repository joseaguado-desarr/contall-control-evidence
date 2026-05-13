package com.contall.dao;

import com.contall.model.RegistroIngreso;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad RegistroIngreso.
 * Gestiona los registros de entrada y salida de visitantes.
 */
public class RegistroIngresoDAO {

    // ==================== CREAR ====================

    /**
     * Registra una nueva entrada de visitante.
     * @param registro objeto RegistroIngreso
     * @return true si se registró correctamente
     */
    public boolean registrarEntrada(RegistroIngreso registro) {
        String sql = "INSERT INTO registros_ingreso (visitante_id, usuario_id, observaciones, estado) "
                   + "VALUES (?, ?, ?, 'DENTRO')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, registro.getVisitanteId());
            ps.setInt(2, registro.getUsuarioId());
            ps.setString(3, registro.getObservaciones());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    registro.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al registrar entrada: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ==================== ACTUALIZAR ====================

    /**
     * Registra la salida de un visitante.
     * @param registroId ID del registro de ingreso
     * @return true si se registró la salida
     */
    public boolean registrarSalida(int registroId) {
        String sql = "UPDATE registros_ingreso SET fecha_salida = CURRENT_TIMESTAMP, estado = 'FUERA' "
                   + "WHERE id = ? AND estado = 'DENTRO'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, registroId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al registrar salida: " + e.getMessage());
        }
        return false;
    }

    // ==================== LEER ====================

    /**
     * Lista todos los registros de ingreso con datos del visitante.
     * @return Lista de registros ordenados por fecha de entrada
     */
    public List<RegistroIngreso> listarTodos() {
        List<RegistroIngreso> registros = new ArrayList<>();
        String sql = "SELECT ri.*, v.nombre AS visitante_nombre, v.documento AS visitante_documento, "
                   + "v.persona_visitar, u.nombre_completo AS usuario_nombre "
                   + "FROM registros_ingreso ri "
                   + "JOIN visitantes v ON ri.visitante_id = v.id "
                   + "JOIN usuarios u ON ri.usuario_id = u.id "
                   + "ORDER BY ri.fecha_entrada DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                registros.add(mapearRegistro(rs));
            }
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al listar registros: " + e.getMessage());
        }
        return registros;
    }

    /**
     * Lista los visitantes que actualmente están dentro (estado = DENTRO).
     * @return Lista de registros activos
     */
    public List<RegistroIngreso> listarActivos() {
        List<RegistroIngreso> registros = new ArrayList<>();
        String sql = "SELECT ri.*, v.nombre AS visitante_nombre, v.documento AS visitante_documento, "
                   + "v.persona_visitar, u.nombre_completo AS usuario_nombre "
                   + "FROM registros_ingreso ri "
                   + "JOIN visitantes v ON ri.visitante_id = v.id "
                   + "JOIN usuarios u ON ri.usuario_id = u.id "
                   + "WHERE ri.estado = 'DENTRO' "
                   + "ORDER BY ri.fecha_entrada DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                registros.add(mapearRegistro(rs));
            }
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al listar registros activos: " + e.getMessage());
        }
        return registros;
    }

    /**
     * Lista registros por rango de fechas (para reportes).
     * @param fechaInicio fecha de inicio
     * @param fechaFin fecha de fin
     * @return Lista de registros en el rango
     */
    public List<RegistroIngreso> listarPorFechas(String fechaInicio, String fechaFin) {
        List<RegistroIngreso> registros = new ArrayList<>();
        String sql = "SELECT ri.*, v.nombre AS visitante_nombre, v.documento AS visitante_documento, "
                   + "v.persona_visitar, u.nombre_completo AS usuario_nombre "
                   + "FROM registros_ingreso ri "
                   + "JOIN visitantes v ON ri.visitante_id = v.id "
                   + "JOIN usuarios u ON ri.usuario_id = u.id "
                   + "WHERE DATE(ri.fecha_entrada) BETWEEN ? AND ? "
                   + "ORDER BY ri.fecha_entrada DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fechaInicio);
            ps.setString(2, fechaFin);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                registros.add(mapearRegistro(rs));
            }
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al listar por fechas: " + e.getMessage());
        }
        return registros;
    }

    /**
     * Busca un registro por su ID.
     * @param id ID del registro
     * @return RegistroIngreso encontrado o null
     */
    public RegistroIngreso buscarPorId(int id) {
        String sql = "SELECT ri.*, v.nombre AS visitante_nombre, v.documento AS visitante_documento, "
                   + "v.persona_visitar, u.nombre_completo AS usuario_nombre "
                   + "FROM registros_ingreso ri "
                   + "JOIN visitantes v ON ri.visitante_id = v.id "
                   + "JOIN usuarios u ON ri.usuario_id = u.id "
                   + "WHERE ri.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapearRegistro(rs);
            }
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al buscar registro: " + e.getMessage());
        }
        return null;
    }

    // ==================== ESTADÍSTICAS ====================

    /**
     * Cuenta el total de registros de ingreso.
     */
    public int contarTotal() {
        String sql = "SELECT COUNT(*) FROM registros_ingreso";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al contar registros: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Cuenta los visitantes actualmente dentro.
     */
    public int contarActivos() {
        String sql = "SELECT COUNT(*) FROM registros_ingreso WHERE estado = 'DENTRO'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al contar activos: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Cuenta los ingresos de hoy.
     */
    public int contarHoy() {
        String sql = "SELECT COUNT(*) FROM registros_ingreso WHERE DATE(fecha_entrada) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[RegistroIngresoDAO] Error al contar ingresos hoy: " + e.getMessage());
        }
        return 0;
    }

    // ==================== UTILIDADES ====================

    /**
     * Mapea un ResultSet a un objeto RegistroIngreso.
     */
    private RegistroIngreso mapearRegistro(ResultSet rs) throws SQLException {
        RegistroIngreso r = new RegistroIngreso();
        r.setId(rs.getInt("id"));
        r.setVisitanteId(rs.getInt("visitante_id"));
        r.setUsuarioId(rs.getInt("usuario_id"));
        r.setFechaEntrada(rs.getTimestamp("fecha_entrada"));
        r.setFechaSalida(rs.getTimestamp("fecha_salida"));
        r.setObservaciones(rs.getString("observaciones"));
        r.setEstado(rs.getString("estado"));
        r.setVisitanteNombre(rs.getString("visitante_nombre"));
        r.setVisitanteDocumento(rs.getString("visitante_documento"));
        r.setPersonaVisitar(rs.getString("persona_visitar"));
        r.setUsuarioNombre(rs.getString("usuario_nombre"));
        return r;
    }
}
