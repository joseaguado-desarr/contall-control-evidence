package com.contall.servlet;

import com.contall.dao.RegistroIngresoDAO;
import com.contall.model.RegistroIngreso;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

/**
 * Servlet que genera reportes de visitantes filtrados por fechas.
 */
@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private final RegistroIngresoDAO registroDAO = new RegistroIngresoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fechaInicio = request.getParameter("fechaInicio");
        String fechaFin = request.getParameter("fechaFin");

        if (fechaInicio != null && fechaFin != null
                && !fechaInicio.isEmpty() && !fechaFin.isEmpty()) {

            List<RegistroIngreso> registros = registroDAO.listarPorFechas(fechaInicio, fechaFin);
            request.setAttribute("registros", registros);
            request.setAttribute("fechaInicio", fechaInicio);
            request.setAttribute("fechaFin", fechaFin);
            request.setAttribute("totalResultados", registros.size());
        }

        request.getRequestDispatcher("/WEB-INF/jsp/reports/index.jsp").forward(request, response);
    }
}
