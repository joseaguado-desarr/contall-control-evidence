package com.contall.filter;

import com.contall.model.Usuario;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filtro de autenticación que protege las rutas del sistema.
 * Redirige al login si el usuario no ha iniciado sesión.
 * Permite acceso libre a: login, registro, recursos estáticos.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("[AuthFilter] Filtro de autenticación inicializado.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        // Rutas públicas que no requieren autenticación
        boolean esRutaPublica = uri.equals(contextPath + "/")
                || uri.equals(contextPath + "/login")
                || uri.equals(contextPath + "/register")
                || uri.contains("/css/")
                || uri.contains("/js/")
                || uri.contains("/img/")
                || uri.endsWith(".css")
                || uri.endsWith(".js")
                || uri.endsWith(".png")
                || uri.endsWith(".jpg")
                || uri.endsWith(".ico")
                || uri.endsWith("index.jsp");

        if (esRutaPublica) {
            chain.doFilter(request, response);
            return;
        }

        // Verificar sesión activa
        HttpSession session = httpRequest.getSession(false);
        boolean estaAutenticado = (session != null && session.getAttribute("usuario") != null);

        if (estaAutenticado) {
            // Verificar restricción por roles para rutas de administración
            if (uri.contains("/users")) {
                Usuario usuario = (Usuario) session.getAttribute("usuario");
                if (!usuario.esAdmin()) {
                    httpResponse.sendRedirect(contextPath + "/dashboard");
                    return;
                }
            }
            chain.doFilter(request, response);
        } else {
            // Guardar la URL solicitada para redirigir después del login
            session = httpRequest.getSession(true);
            session.setAttribute("redirectUrl", uri);
            httpResponse.sendRedirect(contextPath + "/login");
        }
    }

    @Override
    public void destroy() {
        System.out.println("[AuthFilter] Filtro de autenticación destruido.");
    }
}
