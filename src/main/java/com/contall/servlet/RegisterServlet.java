package com.contall.servlet;

import com.contall.dao.UsuarioDAO;
import com.contall.model.Usuario;
import com.contall.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * Servlet que gestiona el registro de nuevos usuarios.
 * Los usuarios registrados se aprueban automáticamente y pueden iniciar sesión de inmediato.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Obtener parámetros del formulario
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String telefono = request.getParameter("telefono");
        String empresa = request.getParameter("empresa");

        // === Validaciones del servidor ===

        // Campos obligatorios
        if (nombre == null || nombre.trim().isEmpty()
                || correo == null || correo.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || confirmPassword == null || confirmPassword.trim().isEmpty()
                || telefono == null || telefono.trim().isEmpty()
                || empresa == null || empresa.trim().isEmpty()) {

            setFormAttributes(request, nombre, correo, telefono, empresa);
            request.setAttribute("error", "Todos los campos son obligatorios.");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
            return;
        }

        // Validar formato de correo
        if (!correo.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setFormAttributes(request, nombre, correo, telefono, empresa);
            request.setAttribute("error", "El formato del correo electrónico no es válido.");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
            return;
        }

        // Validar que las contraseñas coincidan
        if (!password.equals(confirmPassword)) {
            setFormAttributes(request, nombre, correo, telefono, empresa);
            request.setAttribute("error", "Las contraseñas no coinciden.");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
            return;
        }

        // Validar longitud mínima de contraseña
        if (password.length() < 6) {
            setFormAttributes(request, nombre, correo, telefono, empresa);
            request.setAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
            return;
        }

        // Verificar si el correo ya está registrado
        if (usuarioDAO.existeCorreo(correo.trim())) {
            setFormAttributes(request, nombre, correo, telefono, empresa);
            request.setAttribute("error", "Este correo electrónico ya está registrado.");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
            return;
        }

        // === Crear usuario ===
        String passwordHash = PasswordUtil.hashPassword(password);

        Usuario nuevoUsuario = new Usuario(
                nombre.trim(),
                correo.trim(),
                passwordHash,
                telefono.trim(),
                empresa.trim()
        );
        nuevoUsuario.setCodigoVerificacion(null);
        nuevoUsuario.setAprobado(true);
        nuevoUsuario.setRolId(2); // OPERADOR por defecto

        boolean registrado = usuarioDAO.registrar(nuevoUsuario);

        if (registrado) {
            request.setAttribute("exito",
                    "¡Registro exitoso! Ya puede iniciar sesión con sus credenciales.");
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
        } else {
            setFormAttributes(request, nombre, correo, telefono, empresa);
            request.setAttribute("error", "Error al registrar el usuario. Intente nuevamente.");
            request.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(request, response);
        }
    }

    /**
     * Mantiene los datos del formulario para no perderlos al mostrar errores.
     */
    private void setFormAttributes(HttpServletRequest request, String nombre,
                                    String correo, String telefono, String empresa) {
        request.setAttribute("nombre", nombre);
        request.setAttribute("correo", correo);
        request.setAttribute("telefono", telefono);
        request.setAttribute("empresa", empresa);
    }
}
