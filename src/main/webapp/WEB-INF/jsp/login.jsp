<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="ContALL - Sistema de Control de Acceso e Ingreso de Visitantes">
    <title>ContALL - Iniciar Sesión</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="auth-container">
        <div class="auth-card">
            <!-- Logo -->
            <div class="auth-logo">
                <span class="icon">🏢</span>
                <h1>ContALL</h1>
                <p class="subtitle">Control de Acceso e Ingreso</p>
            </div>

            <!-- Alertas -->
            <c:if test="${not empty error}">
                <div class="alert alert-error">
                    <span>⚠️</span> ${error}
                </div>
            </c:if>

            <c:if test="${not empty exito}">
                <div class="alert alert-success">
                    <span>✅</span> ${exito}
                </div>
            </c:if>

            <!-- Formulario de Login -->
            <form id="loginForm" method="POST" action="${pageContext.request.contextPath}/login">

                <div class="form-group">
                    <label for="correo">Correo Electrónico</label>
                    <input type="email" id="correo" name="correo"
                           placeholder="ejemplo@correo.com"
                           value="${correo}" required>
                </div>

                <div class="form-group">
                    <label for="password">Contraseña</label>
                    <input type="password" id="password" name="password"
                           placeholder="Ingrese su contraseña" required>
                </div>

                <div class="checkbox-group">
                    <input type="checkbox" id="terminos" name="terminos">
                    <label for="terminos">Acepto los <a href="#" onclick="alert('Términos y condiciones del sistema ContALL: El uso de este sistema está sujeto a las políticas de la empresa.')">términos y condiciones</a></label>
                </div>

                <button type="submit" class="btn btn-primary" id="loginBtn">
                    🔐 Iniciar Sesión
                </button>
            </form>

            <!-- Enlace a registro -->
            <div class="auth-footer">
                ¿No tiene cuenta? <a href="${pageContext.request.contextPath}/register">Solicitar acceso</a>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
