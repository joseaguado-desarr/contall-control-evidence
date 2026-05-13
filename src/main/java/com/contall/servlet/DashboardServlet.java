package com.contall.servlet;

import com.contall.dao.RegistroIngresoDAO;
import com.contall.dao.UsuarioDAO;
import com.contall.dao.VisitanteDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * Servlet que carga y muestra el dashboard principal.
 * Presenta estadísticas generales del sistema.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final VisitanteDAO visitanteDAO = new VisitanteDAO();
    private final RegistroIngresoDAO registroDAO = new RegistroIngresoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Cargar estadísticas para el dashboard
        request.setAttribute("totalUsuarios", usuarioDAO.contarTotal());
        request.setAttribute("totalVisitantes", visitanteDAO.contarTotal());
        request.setAttribute("totalIngresos", registroDAO.contarTotal());
        request.setAttribute("visitantesActivos", registroDAO.contarActivos());
        request.setAttribute("ingresosHoy", registroDAO.contarHoy());

        // Cargar últimos registros activos
        request.setAttribute("registrosActivos", registroDAO.listarActivos());

        // Cargar usuarios pendientes de aprobación
        request.setAttribute("usuariosPendientes", usuarioDAO.listarPendientes());

        request.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(request, response);
    }
}
