package com.contall.listener;

import com.contall.dao.UsuarioDAO;
import com.contall.model.Usuario;
import com.contall.util.PasswordUtil;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Inicializa la aplicación y asegura que exista un usuario administrador.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    private static final String ADMIN_EMAIL = "admin1998@gmail.com";
    private static final String ADMIN_PASSWORD = "132828";
    private static final String ADMIN_NAME = "Administrador ContALL";
    private static final String ADMIN_COMPANY = "ContALL";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario admin = usuarioDAO.buscarPorCorreo(ADMIN_EMAIL);
            if (admin == null) {
                Usuario nuevoAdmin = new Usuario(
                        ADMIN_NAME,
                        ADMIN_EMAIL,
                        PasswordUtil.hashPassword(ADMIN_PASSWORD),
                        "",
                        ADMIN_COMPANY
                );
                nuevoAdmin.setRolId(1);
                nuevoAdmin.setAprobado(true);
                nuevoAdmin.setActivo(true);
                nuevoAdmin.setCodigoVerificacion(null);
                boolean creado = usuarioDAO.registrar(nuevoAdmin);
                if (creado) {
                    System.out.println("[ContALL] Usuario administrador creado: " + ADMIN_EMAIL);
                } else {
                    System.err.println("[ContALL] No se pudo crear el usuario administrador inicial.");
                }
            } else {
                System.out.println("[ContALL] Usuario administrador existente: " + ADMIN_EMAIL);
            }
        } catch (Exception e) {
            System.err.println("[ContALL] Error inicializando el usuario administrador: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // No es necesario cerrar nada al detener la aplicación.
    }
}
