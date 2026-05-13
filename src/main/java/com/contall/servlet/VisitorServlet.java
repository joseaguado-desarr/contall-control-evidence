package com.contall.servlet;

import com.contall.dao.RegistroIngresoDAO;
import com.contall.dao.VisitanteDAO;
import com.contall.model.RegistroIngreso;
import com.contall.model.Usuario;
import com.contall.model.Visitante;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

/**
 * Servlet que gestiona todas las operaciones de visitantes.
 * Acciones: register, list, edit, update, delete, checkin, checkout
 */
@WebServlet("/visitors/*")
public class VisitorServlet extends HttpServlet {

    private final VisitanteDAO visitanteDAO = new VisitanteDAO();
    private final RegistroIngresoDAO registroDAO = new RegistroIngresoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "/list";

        switch (pathInfo) {
            case "/register":
                // Mostrar formulario de registro de visitante
                request.getRequestDispatcher("/WEB-INF/jsp/visitors/register.jsp").forward(request, response);
                break;

            case "/list":
                // Listar todos los visitantes
                List<Visitante> visitantes = visitanteDAO.listarTodos();
                request.setAttribute("visitantes", visitantes);
                request.getRequestDispatcher("/WEB-INF/jsp/visitors/list.jsp").forward(request, response);
                break;

            case "/edit":
                // Cargar datos del visitante para edición
                String idParam = request.getParameter("id");
                if (idParam != null) {
                    int id = Integer.parseInt(idParam);
                    Visitante visitante = visitanteDAO.buscarPorId(id);
                    if (visitante != null) {
                        request.setAttribute("visitante", visitante);
                        request.getRequestDispatcher("/WEB-INF/jsp/visitors/edit.jsp").forward(request, response);
                        return;
                    }
                }
                response.sendRedirect(request.getContextPath() + "/visitors/list");
                break;

            case "/control":
                // Control de entradas y salidas
                List<RegistroIngreso> registros = registroDAO.listarTodos();
                List<RegistroIngreso> activos = registroDAO.listarActivos();
                request.setAttribute("registros", registros);
                request.setAttribute("activos", activos);
                request.setAttribute("visitantesDisponibles", visitanteDAO.listarTodos());
                request.getRequestDispatcher("/WEB-INF/jsp/visitors/control.jsp").forward(request, response);
                break;

            case "/delete":
                // Eliminar visitante
                String deleteId = request.getParameter("id");
                if (deleteId != null) {
                    visitanteDAO.eliminar(Integer.parseInt(deleteId));
                }
                response.sendRedirect(request.getContextPath() + "/visitors/list?msg=deleted");
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/visitors/list");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) pathInfo = "/register";

        HttpSession session = request.getSession();
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        int usuarioId = usuario.getId();

        switch (pathInfo) {
            case "/register":
                registrarVisitante(request, response, usuarioId);
                break;

            case "/update":
                actualizarVisitante(request, response);
                break;

            case "/checkin":
                registrarEntrada(request, response, usuarioId);
                break;

            case "/checkout":
                registrarSalida(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/visitors/list");
                break;
        }
    }

    /**
     * Registra un nuevo visitante y crea automáticamente un registro de entrada.
     */
    private void registrarVisitante(HttpServletRequest request, HttpServletResponse response,
                                     int usuarioId) throws ServletException, IOException {

        String nombre = request.getParameter("nombre");
        String documento = request.getParameter("documento");
        String personaVisitar = request.getParameter("personaVisitar");
        String motivo = request.getParameter("motivo");
        String observaciones = request.getParameter("observaciones");

        // Validaciones
        if (nombre == null || nombre.trim().isEmpty()
                || documento == null || documento.trim().isEmpty()
                || personaVisitar == null || personaVisitar.trim().isEmpty()) {

            request.setAttribute("error", "Nombre, documento y persona a visitar son obligatorios.");
            request.getRequestDispatcher("/WEB-INF/jsp/visitors/register.jsp").forward(request, response);
            return;
        }

        // Crear visitante
        Visitante visitante = new Visitante(
                nombre.trim(), documento.trim(), personaVisitar.trim(),
                motivo != null ? motivo.trim() : "", usuarioId
        );

        int visitanteId = visitanteDAO.registrar(visitante);

        if (visitanteId > 0) {
            // Crear registro de entrada automáticamente
            RegistroIngreso registro = new RegistroIngreso(visitanteId, usuarioId,
                    observaciones != null ? observaciones.trim() : "");
            registroDAO.registrarEntrada(registro);

            response.sendRedirect(request.getContextPath() + "/visitors/control?msg=registered");
        } else {
            request.setAttribute("error", "Error al registrar el visitante.");
            request.getRequestDispatcher("/WEB-INF/jsp/visitors/register.jsp").forward(request, response);
        }
    }

    /**
     * Actualiza los datos de un visitante existente.
     */
    private void actualizarVisitante(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Integer.parseInt(request.getParameter("id"));
        String nombre = request.getParameter("nombre");
        String documento = request.getParameter("documento");
        String personaVisitar = request.getParameter("personaVisitar");
        String motivo = request.getParameter("motivo");

        Visitante visitante = new Visitante();
        visitante.setId(id);
        visitante.setNombre(nombre.trim());
        visitante.setDocumento(documento.trim());
        visitante.setPersonaVisitar(personaVisitar.trim());
        visitante.setMotivo(motivo != null ? motivo.trim() : "");

        visitanteDAO.actualizar(visitante);
        response.sendRedirect(request.getContextPath() + "/visitors/list?msg=updated");
    }

    /**
     * Registra una entrada para un visitante existente.
     */
    private void registrarEntrada(HttpServletRequest request, HttpServletResponse response,
                                   int usuarioId) throws IOException {

        int visitanteId = Integer.parseInt(request.getParameter("visitanteId"));
        String observaciones = request.getParameter("observaciones");

        RegistroIngreso registro = new RegistroIngreso(visitanteId, usuarioId,
                observaciones != null ? observaciones.trim() : "");

        registroDAO.registrarEntrada(registro);
        response.sendRedirect(request.getContextPath() + "/visitors/control?msg=checkedin");
    }

    /**
     * Registra la salida de un visitante.
     */
    private void registrarSalida(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int registroId = Integer.parseInt(request.getParameter("registroId"));
        registroDAO.registrarSalida(registroId);
        response.sendRedirect(request.getContextPath() + "/visitors/control?msg=checkedout");
    }
}
