package com.contall.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.io.InputStream;
import java.util.Properties;

/**
 * Utilidad para el envío de correos electrónicos usando JavaMail API.
 * Configura SMTP de Gmail para notificaciones del sistema.
 */
public class EmailUtil {

    private static String SMTP_HOST;
    private static String SMTP_PORT;
    private static String USERNAME;
    private static String PASSWORD;
    private static String ADMIN_EMAIL;

    // Cargar configuración de correo desde db.properties
    static {
        try {
            Properties props = new Properties();
            InputStream input = EmailUtil.class.getClassLoader()
                    .getResourceAsStream("db.properties");

            if (input != null) {
                props.load(input);
                SMTP_HOST = props.getProperty("mail.smtp.host", "smtp.gmail.com");
                SMTP_PORT = props.getProperty("mail.smtp.port", "587");
                USERNAME = props.getProperty("mail.username", "");
                PASSWORD = props.getProperty("mail.password", "");
                ADMIN_EMAIL = props.getProperty("mail.admin.email", "aguadojose20@gmail.com");
                input.close();
            }
        } catch (Exception e) {
            System.err.println("[EmailUtil] Error al cargar configuración de correo: " + e.getMessage());
        }
    }

    /**
     * Envía un correo de notificación al administrador cuando un nuevo usuario se registra.
     * Incluye los datos del usuario y el código de verificación.
     *
     * @param nombreUsuario nombre completo del nuevo usuario
     * @param correoUsuario correo del nuevo usuario
     * @param telefono teléfono del nuevo usuario
     * @param empresa empresa/conjunto del nuevo usuario
     * @param codigoVerificacion código generado para aprobación
     */
    public static void enviarNotificacionRegistro(String nombreUsuario, String correoUsuario,
                                                   String telefono, String empresa,
                                                   String codigoVerificacion) {
        String asunto = "🔔 ContALL - Nuevo Registro de Usuario Pendiente";
        String cuerpo = construirCuerpoEmail(nombreUsuario, correoUsuario, telefono, empresa, codigoVerificacion);

        enviarCorreo(ADMIN_EMAIL, asunto, cuerpo);
    }

    /**
     * Envía un correo electrónico.
     *
     * @param destinatario correo del destinatario
     * @param asunto asunto del correo
     * @param cuerpoHtml cuerpo del correo en formato HTML
     */
    public static void enviarCorreo(String destinatario, String asunto, String cuerpoHtml) {
        // Verificar que las credenciales estén configuradas
        if (USERNAME == null || USERNAME.isEmpty() || PASSWORD == null
                || PASSWORD.isEmpty() || "TU_APP_PASSWORD_AQUI".equals(PASSWORD)) {
            System.out.println("[EmailUtil] ⚠ Correo no enviado - Credenciales no configuradas.");
            System.out.println("[EmailUtil] Para: " + destinatario);
            System.out.println("[EmailUtil] Asunto: " + asunto);
            System.out.println("[EmailUtil] Configure mail.username y mail.password en db.properties");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USERNAME, PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(USERNAME, "ContALL Sistema"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject(asunto);
            message.setContent(cuerpoHtml, "text/html; charset=UTF-8");

            Transport.send(message);
            System.out.println("[EmailUtil] ✓ Correo enviado exitosamente a: " + destinatario);

        } catch (Exception e) {
            System.err.println("[EmailUtil] ✗ Error al enviar correo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Construye el cuerpo HTML del correo de notificación de registro.
     */
    private static String construirCuerpoEmail(String nombre, String correo,
                                                String telefono, String empresa,
                                                String codigo) {
        return "<!DOCTYPE html>"
             + "<html><head><meta charset='UTF-8'></head>"
             + "<body style='font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;'>"
             + "<div style='max-width: 600px; margin: 0 auto; background: #fff; border-radius: 10px; "
             + "box-shadow: 0 2px 10px rgba(0,0,0,0.1); overflow: hidden;'>"
             + "<div style='background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); "
             + "color: white; padding: 30px; text-align: center;'>"
             + "<h1 style='margin: 0;'>🏢 ContALL</h1>"
             + "<p style='margin: 5px 0 0;'>Nuevo Registro de Usuario</p>"
             + "</div>"
             + "<div style='padding: 30px;'>"
             + "<h2 style='color: #333;'>Solicitud de Registro Pendiente</h2>"
             + "<p>Un nuevo usuario se ha registrado y requiere su aprobación:</p>"
             + "<table style='width: 100%; border-collapse: collapse; margin: 20px 0;'>"
             + "<tr><td style='padding: 10px; border-bottom: 1px solid #eee; font-weight: bold; color: #555;'>Nombre:</td>"
             + "<td style='padding: 10px; border-bottom: 1px solid #eee;'>" + nombre + "</td></tr>"
             + "<tr><td style='padding: 10px; border-bottom: 1px solid #eee; font-weight: bold; color: #555;'>Correo:</td>"
             + "<td style='padding: 10px; border-bottom: 1px solid #eee;'>" + correo + "</td></tr>"
             + "<tr><td style='padding: 10px; border-bottom: 1px solid #eee; font-weight: bold; color: #555;'>Teléfono:</td>"
             + "<td style='padding: 10px; border-bottom: 1px solid #eee;'>" + telefono + "</td></tr>"
             + "<tr><td style='padding: 10px; border-bottom: 1px solid #eee; font-weight: bold; color: #555;'>Empresa:</td>"
             + "<td style='padding: 10px; border-bottom: 1px solid #eee;'>" + empresa + "</td></tr>"
             + "</table>"
             + "<div style='background: #f8f9fa; border-radius: 8px; padding: 20px; text-align: center; margin: 20px 0;'>"
             + "<p style='margin: 0 0 10px; color: #555;'>Código de Verificación:</p>"
             + "<h2 style='margin: 0; color: #667eea; letter-spacing: 5px; font-size: 32px;'>" + codigo + "</h2>"
             + "</div>"
             + "<p style='color: #888; font-size: 12px;'>Use este código para aprobar al usuario desde el panel de administración.</p>"
             + "</div>"
             + "<div style='background: #f8f9fa; padding: 15px; text-align: center; color: #999; font-size: 12px;'>"
             + "ContALL - Sistema de Control de Acceso © 2026"
             + "</div></div></body></html>";
    }
}
