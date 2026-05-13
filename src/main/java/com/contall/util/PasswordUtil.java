package com.contall.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilidad para encriptación y verificación de contraseñas usando BCrypt.
 * Proporciona seguridad robusta contra ataques de fuerza bruta.
 */
public class PasswordUtil {

    // Factor de costo para el hash BCrypt (10-12 es un buen balance)
    private static final int COST_FACTOR = 10;

    /**
     * Encripta una contraseña en texto plano usando BCrypt.
     * @param plainPassword contraseña en texto plano
     * @return hash BCrypt de la contraseña
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(COST_FACTOR));
    }

    /**
     * Verifica si una contraseña en texto plano coincide con un hash BCrypt.
     * @param plainPassword contraseña en texto plano
     * @param hashedPassword hash BCrypt almacenado
     * @return true si las contraseñas coinciden
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            // Soporte de compatibilidad para contraseñas antiguas en texto plano
            if (hashedPassword != null && !hashedPassword.startsWith("$2a$")) {
                return plainPassword.equals(hashedPassword);
            }
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            System.err.println("[PasswordUtil] Error al verificar contraseña: " + e.getMessage());
            return false;
        }
    }

    /**
     * Genera un código de verificación aleatorio de 6 caracteres.
     * @return código alfanumérico de verificación
     */
    public static String generarCodigoVerificacion() {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder codigo = new StringBuilder();
        java.util.Random random = new java.util.Random();

        for (int i = 0; i < 6; i++) {
            int index = random.nextInt(caracteres.length());
            codigo.append(caracteres.charAt(index));
        }

        return codigo.toString();
    }
}
