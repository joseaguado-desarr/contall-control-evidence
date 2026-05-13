<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Editar Visitante</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="dashboard-layout">
        <div class="sidebar-overlay" id="sidebarOverlay"></div>

        <!-- SIDEBAR -->
        <aside class="sidebar" id="sidebar">
            <div class="sidebar-header">
                <span class="brand-icon">🏢</span><h2>ContALL</h2><p>Control de Acceso</p>
            </div>
            <nav class="sidebar-nav">
                <div class="nav-section">
                    <div class="nav-section-title">Principal</div>
                    <a href="${pageContext.request.contextPath}/dashboard" class="nav-link"><span class="nav-icon">📊</span> Dashboard</a>
                </div>
                <div class="nav-section">
                    <div class="nav-section-title">Visitantes</div>
                    <a href="${pageContext.request.contextPath}/visitors/register" class="nav-link"><span class="nav-icon">📝</span> Registrar Visitante</a>
                    <a href="${pageContext.request.contextPath}/visitors/list" class="nav-link active"><span class="nav-icon">👥</span> Lista de Visitantes</a>
                    <a href="${pageContext.request.contextPath}/visitors/control" class="nav-link"><span class="nav-icon">🚪</span> Control Entrada/Salida</a>
                </div>
                <div class="nav-section">
                    <div class="nav-section-title">Administración</div>
                    <c:if test="${sessionScope.usuarioRol == 'ADMIN'}">
                        <a href="${pageContext.request.contextPath}/users/manage" class="nav-link"><span class="nav-icon">⚙️</span> Gestión de Usuarios</a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/reports" class="nav-link"><span class="nav-icon">📈</span> Reportes</a>
                </div>
                <div class="nav-section">
                    <div class="nav-section-title">Sesión</div>
                    <a href="${pageContext.request.contextPath}/logout" class="nav-link"><span class="nav-icon">🚪</span> Cerrar Sesión</a>
                </div>
            </nav>
            <div class="sidebar-footer">
                <div class="sidebar-user">
                    <div class="user-avatar">${sessionScope.usuarioNombre.substring(0, 1)}</div>
                    <div class="user-info">
                        <div class="user-name">${sessionScope.usuarioNombre}</div>
                        <div class="user-role">${sessionScope.usuarioRol}</div>
                    </div>
                </div>
            </div>
        </aside>

        <!-- MAIN -->
        <main class="main-content">
            <div class="content-header">
                <div>
                    <button class="sidebar-toggle" id="sidebarToggle">☰</button>
                    <h1>Editar Visitante</h1>
                    <span class="breadcrumb">Visitantes / Editar / ${visitante.nombre}</span>
                </div>
            </div>

            <div class="content-body">
                <div class="form-card animate-fade">
                    <h2>✏️ Editar Datos del Visitante</h2>

                    <form method="POST" action="${pageContext.request.contextPath}/visitors/update">
                        <input type="hidden" name="id" value="${visitante.id}">

                        <div class="form-row">
                            <div class="form-group">
                                <label for="nombre">Nombre Completo *</label>
                                <input type="text" id="nombre" name="nombre"
                                       value="${visitante.nombre}" required>
                            </div>
                            <div class="form-group">
                                <label for="documento">Número de Documento *</label>
                                <input type="text" id="documento" name="documento"
                                       value="${visitante.documento}" required>
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="personaVisitar">Persona a Visitar *</label>
                            <input type="text" id="personaVisitar" name="personaVisitar"
                                   value="${visitante.personaVisitar}" required>
                        </div>

                        <div class="form-group">
                            <label for="motivo">Motivo de la Visita</label>
                            <textarea id="motivo" name="motivo">${visitante.motivo}</textarea>
                        </div>

                        <div style="display:flex; gap:12px;">
                            <button type="submit" class="btn btn-primary" style="flex:1;">
                                💾 Guardar Cambios
                            </button>
                            <a href="${pageContext.request.contextPath}/visitors/list"
                               class="btn btn-outline" style="flex:1;">
                                ← Cancelar
                            </a>
                        </div>
                    </form>
                </div>
            </div>
        </main>
    </div>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
