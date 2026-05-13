<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Error del servidor</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="auth-container">
        <div class="auth-card" style="text-align:center;">
            <span style="font-size:5rem; display:block; margin-bottom:20px;">⚠️</span>
            <h1 style="font-size:3rem; color:var(--text-primary); margin-bottom:10px;">500</h1>
            <p style="color:var(--text-secondary); margin-bottom:30px;">
                Ha ocurrido un error interno del servidor. Por favor intente nuevamente.
            </p>
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary" style="width:auto;">
                ← Volver al Dashboard
            </a>
        </div>
    </div>
</body>
</html>
