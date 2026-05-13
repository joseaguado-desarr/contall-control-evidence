package com.contall.dao;

import com.contall.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para la entidad Usuario.
 * Gestiona todas las operaciones CRUD y de autenticación.
 */
public class UsuarioDAO {

    // ==================== CREAR ====================

    /**
     * Registra un nuevo usuario en la base de datos.
     * @param usuario objeto Usuario con los datos a insertar
     * @return true si se insertó correctamente
     */
    public boolean registrar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nombre_completo, correo, password_hash, telefono, empresa, rol_id, codigo_verificacion, aprobado) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario.getNombreCompleto());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getPasswordHash());
            ps.setString(4, usuario.getTelefono());
            ps.setString(5, usuario.getEmpresa());
            ps.setInt(6, usuario.getRolId());
            ps.setString(7, usuario.getCodigoVerificacion());
            ps.setBoolean(8, usuario.isAprobado());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al registrar usuario: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ==================== LEER ====================

    /**
     * Busca un usuario por su correo electrónico.
     * @param correo correo del usuario
     * @return Usuario encontrado o null
     */
    public Usuario buscarPorCorreo(String correo) {
        String sql = "SELECT u.*, r.nombre AS rol_nombre FROM usuarios u "
                   + "JOIN roles r ON u.rol_id = r.id WHERE u.correo = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapearUsuario(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al buscar usuario por correo: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Busca un usuario por su ID.
     * @param id ID del usuario
     * @return Usuario encontrado o null
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT u.*, r.nombre AS rol_nombre FROM usuarios u "
                   + "JOIN roles r ON u.rol_id = r.id WHERE u.id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapearUsuario(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al buscar usuario por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lista todos los usuarios del sistema.
     * @return Lista de usuarios
     */
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT u.*, r.nombre AS rol_nombre FROM usuarios u "
                   + "JOIN roles r ON u.rol_id = r.id ORDER BY u.fecha_registro DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al listar usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    /**
     * Lista usuarios pendientes de aprobación.
     * @return Lista de usuarios sin aprobar
     */
    public List<Usuario> listarPendientes() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT u.*, r.nombre AS rol_nombre FROM usuarios u "
                   + "JOIN roles r ON u.rol_id = r.id WHERE u.aprobado = 0 ORDER BY u.fecha_registro DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al listar usuarios pendientes: " + e.getMessage());
        }
        return usuarios;
    }

    // ==================== ACTUALIZAR ====================

    /**
     * Aprueba un usuario usando su código de verificación.
     * @param usuarioId ID del usuario
     * @param codigo código de verificación
     * @return true si se aprobó correctamente
     */
    public boolean aprobar(int usuarioId, String codigo) {
        String sql = "UPDATE usuarios SET aprobado = 1 WHERE id = ? AND codigo_verificacion = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al aprobar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Aprueba un usuario directamente por ID (para admins).
     * @param usuarioId ID del usuario
     * @return true si se aprobó
     */
    public boolean aprobarDirecto(int usuarioId) {
        String sql = "UPDATE usuarios SET aprobado = 1 WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al aprobar usuario: " + e.getMessage());
        }
        return false;
    }

    /**
     * Actualiza la fecha de último acceso del usuario.
     * @param usuarioId ID del usuario
     */
    public void actualizarUltimoAcceso(int usuarioId) {
        String sql = "UPDATE usuarios SET ultimo_acceso = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al actualizar último acceso: " + e.getMessage());
        }
    }

    /**
     * Actualiza los datos de un usuario.
     * @param usuario objeto Usuario con datos actualizados
     * @return true si se actualizó
     */
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET nombre_completo = ?, telefono = ?, empresa = ?, "
                   + "rol_id = ?, activo = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombreCompleto());
            ps.setString(2, usuario.getTelefono());
            ps.setString(3, usuario.getEmpresa());
            ps.setInt(4, usuario.getRolId());
            ps.setBoolean(5, usuario.isActivo());
            ps.setInt(6, usuario.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al actualizar usuario: " + e.getMessage());
        }
        return false;
    }

    // ==================== ELIMINAR ====================

    /**
     * Elimina un usuario por su ID.
     * @param id ID del usuario a eliminar
     * @return true si se eliminó
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ? AND rol_id != 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al eliminar usuario: " + e.getMessage());
        }
        return false;
    }

    // ==================== ESTADÍSTICAS ====================

    /**
     * Cuenta el total de usuarios registrados.
     * @return total de usuarios
     */
    public int contarTotal() {
        String sql = "SELECT COUNT(*) FROM usuarios";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al contar usuarios: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Verifica si ya existe un usuario con el correo dado.
     * @param correo correo a verificar
     * @return true si ya existe
     */
    public boolean existeCorreo(String correo) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE correo = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, correo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.err.println("[UsuarioDAO] Error al verificar correo: " + e.getMessage());
        }
        return false;
    }

    // ==================== UTILIDADES ====================

    /**
     * Mapea un ResultSet a un objeto Usuario.
     */
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombreCompleto(rs.getString("nombre_completo"));
        u.setCorreo(rs.getString("correo"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setTelefono(rs.getString("telefono"));
        u.setEmpresa(rs.getString("empresa"));
        u.setRolId(rs.getInt("rol_id"));
        u.setRolNombre(rs.getString("rol_nombre"));
        u.setCodigoVerificacion(rs.getString("codigo_verificacion"));
        u.setAprobado(rs.getBoolean("aprobado"));
        u.setActivo(rs.getBoolean("activo"));
        u.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        u.setUltimoAcceso(rs.getTimestamp("ultimo_acceso"));
        return u;
    }
}
