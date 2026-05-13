package com.contall.servlet;

import com.contall.dao.UsuarioDAO;
import com.contall.model.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

/**
 * Servlet para la gestión de usuarios (solo administradores).
 * Permite listar, aprobar y eliminar usuarios.
 */
@WebServlet("/users/*")
public class UserManagementServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "/manage";

        switch (pathInfo) {
            case "/manage":
                // Listar todos los usuarios
                List<Usuario> usuarios = usuarioDAO.listarTodos();
                List<Usuario> pendientes = usuarioDAO.listarPendientes();
                request.setAttribute("usuarios", usuarios);
                request.setAttribute("pendientes", pendientes);
                request.getRequestDispatcher("/WEB-INF/jsp/users/manage.jsp").forward(request, response);
                break;

            case "/approve":
                // Aprobar usuario
                String approveId = request.getParameter("id");
                if (approveId != null) {
                    usuarioDAO.aprobarDirecto(Integer.parseInt(approveId));
                }
                response.sendRedirect(request.getContextPath() + "/users/manage?msg=approved");
                break;

            case "/delete":
                // Eliminar usuario
                String deleteId = request.getParameter("id");
                if (deleteId != null) {
                    usuarioDAO.eliminar(Integer.parseInt(deleteId));
                }
                response.sendRedirect(request.getContextPath() + "/users/manage?msg=deleted");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/users/manage");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "/approve";

        switch (pathInfo) {
            case "/create":
                String nombre = request.getParameter("nombre");
                String correo = request.getParameter("correo");
                String password = request.getParameter("password");
                String confirmPassword = request.getParameter("confirmPassword");
                String telefono = request.getParameter("telefono");
                String empresa = request.getParameter("empresa");

                if (nombre == null || nombre.trim().isEmpty()
                        || correo == null || correo.trim().isEmpty()
                        || password == null || password.trim().isEmpty()
                        || confirmPassword == null || confirmPassword.trim().isEmpty()
                        || telefono == null || telefono.trim().isEmpty()
                        || empresa == null || empresa.trim().isEmpty()) {
                    response.sendRedirect(request.getContextPath() + "/users/manage?error=missing_fields");
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    response.sendRedirect(request.getContextPath() + "/users/manage?error=password_mismatch");
                    return;
                }

                if (usuarioDAO.existeCorreo(correo.trim())) {
                    response.sendRedirect(request.getContextPath() + "/users/manage?error=email_exists");
                    return;
                }

                Usuario nuevoUsuario = new Usuario(
                        nombre.trim(),
                        correo.trim(),
                        com.contall.util.PasswordUtil.hashPassword(password),
                        telefono.trim(),
                        empresa.trim()
                );
                nuevoUsuario.setRolId(2); // OPERADOR por defecto
                nuevoUsuario.setAprobado(true);
                nuevoUsuario.setCodigoVerificacion(null);

                if (usuarioDAO.registrar(nuevoUsuario)) {
                    response.sendRedirect(request.getContextPath() + "/users/manage?msg=created");
                } else {
                    response.sendRedirect(request.getContextPath() + "/users/manage?error=register_failed");
                }
                break;

            case "/approve-code":
                // Aprobar por código de verificación
                String userId = request.getParameter("userId");
                String codigo = request.getParameter("codigo");

                if (userId != null && codigo != null) {
                    boolean aprobado = usuarioDAO.aprobar(Integer.parseInt(userId), codigo.trim());
                    if (aprobado) {
                        response.sendRedirect(request.getContextPath() + "/users/manage?msg=approved");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/users/manage?error=invalid_code");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/users/manage?error=missing_data");
                }
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/users/manage");
                break;
        }
    }
}
