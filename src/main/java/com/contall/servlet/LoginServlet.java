package com.contall.servlet;

import com.contall.dao.UsuarioDAO;
import com.contall.model.Usuario;
import com.contall.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * Servlet que gestiona el inicio de sesión de usuarios.
 * GET: muestra el formulario de login
 * POST: valida credenciales y crea la sesión
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Si ya tiene sesión activa, redirigir al dashboard
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuario") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String correo = request.getParameter("correo");
        String password = request.getParameter("password");
        String terminos = request.getParameter("terminos");

        // === Validaciones del servidor ===

        // Validar campos vacíos
        if (correo == null || correo.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Todos los campos son obligatorios.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // Validar formato de correo
        if (!correo.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            request.setAttribute("error", "El formato del correo electrónico no es válido.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // Validar checkbox de términos
        if (terminos == null) {
            request.setAttribute("error", "Debe aceptar los términos y condiciones.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // === Buscar usuario y verificar contraseña ===
        Usuario usuario = usuarioDAO.buscarPorCorreo(correo.trim());

        if (usuario == null) {
            request.setAttribute("error", "Correo electrónico o contraseña incorrectos.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // Verificar contraseña con BCrypt
        if (!PasswordUtil.checkPassword(password, usuario.getPasswordHash())) {
            request.setAttribute("error", "Correo electrónico o contraseña incorrectos.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // Verificar si el usuario está activo
        if (!usuario.isActivo()) {
            request.setAttribute("error", "Su cuenta ha sido desactivada. Contacte al administrador.");
            request.setAttribute("correo", correo);
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
            return;
        }

        // === Login exitoso: crear sesión ===
        HttpSession session = request.getSession(true);
        session.setAttribute("usuario", usuario);
        session.setAttribute("usuarioId", usuario.getId());
        session.setAttribute("usuarioNombre", usuario.getNombreCompleto());
        session.setAttribute("usuarioRol", usuario.getRolNombre());
        session.setMaxInactiveInterval(30 * 60); // 30 minutos

        // Actualizar último acceso
        usuarioDAO.actualizarUltimoAcceso(usuario.getId());

        // Redirigir al dashboard o a la URL guardada
        String redirectUrl = (String) session.getAttribute("redirectUrl");
        if (redirectUrl != null && !redirectUrl.isEmpty()) {
            session.removeAttribute("redirectUrl");
            response.sendRedirect(redirectUrl);
        } else {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }
}
