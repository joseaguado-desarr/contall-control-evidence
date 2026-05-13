<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="ContALL - Solicitar acceso al sistema">
    <title>ContALL - Solicitar Acceso</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="auth-container">
        <div class="auth-card" style="max-width: 520px;">
            <!-- Logo -->
            <div class="auth-logo">
                <span class="icon">📋</span>
                <h1>ContALL</h1>
                <p class="subtitle">Solicitud de Registro</p>
            </div>

            <!-- Alertas -->
            <c:if test="${not empty error}">
                <div class="alert alert-error">
                    <span>⚠️</span> ${error}
                </div>
            </c:if>

            <!-- Formulario de Registro -->
            <form id="registerForm" method="POST" action="${pageContext.request.contextPath}/register">

                <div class="form-group">
                    <label for="nombre">Nombre Completo *</label>
                    <input type="text" id="nombre" name="nombre"
                           placeholder="Ingrese su nombre completo"
                           value="${nombre}" required>
                </div>

                <div class="form-group">
                    <label for="correo">Correo Electrónico *</label>
                    <input type="email" id="correo" name="correo"
                           placeholder="ejemplo@correo.com"
                           value="${correo}" required>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="password">Contraseña *</label>
                        <input type="password" id="password" name="password"
                               placeholder="Mínimo 6 caracteres" required>
                    </div>
                    <div class="form-group">
                        <label for="confirmPassword">Confirmar Contraseña *</label>
                        <input type="password" id="confirmPassword" name="confirmPassword"
                               placeholder="Repita la contraseña" required>
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="telefono">Teléfono *</label>
                        <input type="tel" id="telefono" name="telefono"
                               placeholder="Ej: 3001234567"
                               value="${telefono}" required>
                    </div>
                    <div class="form-group">
                        <label for="empresa">Empresa o Conjunto *</label>
                        <input type="text" id="empresa" name="empresa"
                               placeholder="Nombre de la empresa"
                               value="${empresa}" required>
                    </div>
                </div>

                <div class="alert alert-info" style="margin-top: 5px;">
                    <span>ℹ️</span> Su solicitud será revisada por el administrador. Recibirá acceso una vez sea aprobada.
                </div>

                <button type="submit" class="btn btn-primary" id="registerBtn">
                    📝 Enviar Solicitud
                </button>
            </form>

            <!-- Enlace a login -->
            <div class="auth-footer">
                ¿Ya tiene cuenta? <a href="${pageContext.request.contextPath}/login">Iniciar Sesión</a>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
