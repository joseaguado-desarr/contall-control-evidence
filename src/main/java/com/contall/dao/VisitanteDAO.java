package com.contall.dao;

import com.contall.model.Visitante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Visitante.
 * Gestiona todas las operaciones CRUD de visitantes.
 */
public class VisitanteDAO {

    // ==================== CREAR ====================

    /**
     * Registra un nuevo visitante en la base de datos.
     * @param visitante objeto Visitante con los datos
     * @return ID generado del nuevo visitante, o -1 si falla
     */
    public int registrar(Visitante visitante) {
        String sql = "INSERT INTO visitantes (nombre, documento, persona_visitar, motivo, usuario_registro_id) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, visitante.getNombre());
            ps.setString(2, visitante.getDocumento());
            ps.setString(3, visitante.getPersonaVisitar());
            ps.setString(4, visitante.getMotivo());
            ps.setInt(5, visitante.getUsuarioRegistroId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    visitante.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al registrar visitante: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    // ==================== LEER ====================

    /**
     * Busca un visitante por su ID.
     * @param id ID del visitante
     * @return Visitante encontrado o null
     */
    public Visitante buscarPorId(int id) {
        String sql = "SELECT v.*, u.nombre_completo AS usuario_nombre FROM visitantes v "
                   + "JOIN usuarios u ON v.usuario_registro_id = u.id WHERE v.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapearVisitante(rs);
            }
        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al buscar visitante: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca visitantes por número de documento.
     * @param documento número de documento
     * @return Lista de visitantes con ese documento
     */
    public List<Visitante> buscarPorDocumento(String documento) {
        List<Visitante> visitantes = new ArrayList<>();
        String sql = "SELECT v.*, u.nombre_completo AS usuario_nombre FROM visitantes v "
                   + "JOIN usuarios u ON v.usuario_registro_id = u.id WHERE v.documento = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, documento);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                visitantes.add(mapearVisitante(rs));
            }
        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al buscar por documento: " + e.getMessage());
        }
        return visitantes;
    }

    /**
     * Lista todos los visitantes.
     * @return Lista de visitantes ordenados por fecha de registro
     */
    public List<Visitante> listarTodos() {
        List<Visitante> visitantes = new ArrayList<>();
        String sql = "SELECT v.*, u.nombre_completo AS usuario_nombre FROM visitantes v "
                   + "JOIN usuarios u ON v.usuario_registro_id = u.id ORDER BY v.fecha_registro DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                visitantes.add(mapearVisitante(rs));
            }
        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al listar visitantes: " + e.getMessage());
        }
        return visitantes;
    }

    // ==================== ACTUALIZAR ====================

    /**
     * Actualiza los datos de un visitante.
     * @param visitante objeto Visitante con datos actualizados
     * @return true si se actualizó
     */
    public boolean actualizar(Visitante visitante) {
        String sql = "UPDATE visitantes SET nombre = ?, documento = ?, persona_visitar = ?, "
                   + "motivo = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, visitante.getNombre());
            ps.setString(2, visitante.getDocumento());
            ps.setString(3, visitante.getPersonaVisitar());
            ps.setString(4, visitante.getMotivo());
            ps.setInt(5, visitante.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al actualizar visitante: " + e.getMessage());
        }
        return false;
    }

    // ==================== ELIMINAR ====================

    /**
     * Elimina un visitante por su ID.
     * @param id ID del visitante
     * @return true si se eliminó
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM visitantes WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al eliminar visitante: " + e.getMessage());
        }
        return false;
    }

    // ==================== ESTADÍSTICAS ====================

    /**
     * Cuenta el total de visitantes registrados.
     * @return total de visitantes
     */
    public int contarTotal() {
        String sql = "SELECT COUNT(*) FROM visitantes";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[VisitanteDAO] Error al contar visitantes: " + e.getMessage());
        }
        return 0;
    }

    // ==================== UTILIDADES ====================

    /**
     * Mapea un ResultSet a un objeto Visitante.
     */
    private Visitante mapearVisitante(ResultSet rs) throws SQLException {
        Visitante v = new Visitante();
        v.setId(rs.getInt("id"));
        v.setNombre(rs.getString("nombre"));
        v.setDocumento(rs.getString("documento"));
        v.setPersonaVisitar(rs.getString("persona_visitar"));
        v.setMotivo(rs.getString("motivo"));
        v.setUsuarioRegistroId(rs.getInt("usuario_registro_id"));
        v.setUsuarioRegistroNombre(rs.getString("usuario_nombre"));
        v.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        return v;
    }
}
