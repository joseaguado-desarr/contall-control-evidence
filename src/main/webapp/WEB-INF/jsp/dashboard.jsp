<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="dashboard-layout">

        <!-- Overlay para mobile -->
        <div class="sidebar-overlay" id="sidebarOverlay"></div>

        <!-- === SIDEBAR === -->
        <aside class="sidebar" id="sidebar">
            <div class="sidebar-header">
                <span class="brand-icon">🏢</span>
                <h2>ContALL</h2>
                <p>Control de Acceso</p>
            </div>

            <nav class="sidebar-nav">
                <div class="nav-section">
                    <div class="nav-section-title">Principal</div>
                    <a href="${pageContext.request.contextPath}/dashboard" class="nav-link active">
                        <span class="nav-icon">📊</span> Dashboard
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">Visitantes</div>
                    <a href="${pageContext.request.contextPath}/visitors/register" class="nav-link">
                        <span class="nav-icon">📝</span> Registrar Visitante
                    </a>
                    <a href="${pageContext.request.contextPath}/visitors/list" class="nav-link">
                        <span class="nav-icon">👥</span> Lista de Visitantes
                    </a>
                    <a href="${pageContext.request.contextPath}/visitors/control" class="nav-link">
                        <span class="nav-icon">🚪</span> Control Entrada/Salida
                        <c:if test="${visitantesActivos > 0}">
                            <span class="badge">${visitantesActivos}</span>
                        </c:if>
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">Administración</div>
                    <c:if test="${sessionScope.usuarioRol == 'ADMIN'}">
                        <a href="${pageContext.request.contextPath}/users/manage" class="nav-link">
                            <span class="nav-icon">⚙️</span> Gestión de Usuarios
                            <c:if test="${not empty usuariosPendientes && usuariosPendientes.size() > 0}">
                                <span class="badge">${usuariosPendientes.size()}</span>
                            </c:if>
                        </a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/reports" class="nav-link">
                        <span class="nav-icon">📈</span> Reportes
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">Sesión</div>
                    <a href="${pageContext.request.contextPath}/logout" class="nav-link">
                        <span class="nav-icon">🚪</span> Cerrar Sesión
                    </a>
                </div>
            </nav>

            <div class="sidebar-footer">
                <div class="sidebar-user">
                    <div class="user-avatar">
                        ${sessionScope.usuarioNombre.substring(0, 1)}
                    </div>
                    <div class="user-info">
                        <div class="user-name">${sessionScope.usuarioNombre}</div>
                        <div class="user-role">${sessionScope.usuarioRol}</div>
                    </div>
                </div>
            </div>
        </aside>

        <!-- === MAIN CONTENT === -->
        <main class="main-content">
            <div class="content-header">
                <div>
                    <button class="sidebar-toggle" id="sidebarToggle">☰</button>
                    <h1>Dashboard</h1>
                    <span class="breadcrumb" id="liveClock"></span>
                </div>
                <div class="header-actions">
                    <a href="${pageContext.request.contextPath}/visitors/register" class="btn btn-primary btn-sm">
                        ➕ Nuevo Visitante
                    </a>
                </div>
            </div>

            <div class="content-body">
                <!-- === ESTADÍSTICAS === -->
                <div class="stats-grid">
                    <div class="stat-card stat-primary animate-scale">
                        <span class="stat-icon">👥</span>
                        <div class="stat-value">${totalVisitantes}</div>
                        <div class="stat-label">Visitantes Registrados</div>
                    </div>
                    <div class="stat-card stat-info animate-scale" style="animation-delay: 0.1s;">
                        <span class="stat-icon">🏠</span>
                        <div class="stat-value">${visitantesActivos}</div>
                        <div class="stat-label">Visitantes Dentro</div>
                    </div>
                    <div class="stat-card stat-success animate-scale" style="animation-delay: 0.2s;">
                        <span class="stat-icon">📋</span>
                        <div class="stat-value">${ingresosHoy}</div>
                        <div class="stat-label">Ingresos Hoy</div>
                    </div>
                    <div class="stat-card stat-warning animate-scale" style="animation-delay: 0.3s;">
                        <span class="stat-icon">🔐</span>
                        <div class="stat-value">${totalUsuarios}</div>
                        <div class="stat-label">Usuarios del Sistema</div>
                    </div>
                </div>

                <!-- === VISITANTES ACTUALMENTE DENTRO === -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>🟢 Visitantes Actualmente Dentro</h2>
                        <a href="${pageContext.request.contextPath}/visitors/control" class="btn btn-outline btn-sm">
                            Ver control completo
                        </a>
                    </div>
                    <div class="card-body no-padding">
                        <c:choose>
                            <c:when test="${not empty registrosActivos && registrosActivos.size() > 0}">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>Visitante</th>
                                            <th>Documento</th>
                                            <th>Visita a</th>
                                            <th>Hora Entrada</th>
                                            <th>Estado</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="reg" items="${registrosActivos}">
                                            <tr>
                                                <td><strong>${reg.visitanteNombre}</strong></td>
                                                <td>${reg.visitanteDocumento}</td>
                                                <td>${reg.personaVisitar}</td>
                                                <td>${reg.fechaEntrada}</td>
                                                <td>
                                                    <span class="status-badge status-inside">
                                                        <span class="status-dot"></span> Dentro
                                                    </span>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:when>
                            <c:otherwise>
                                <div class="empty-state">
                                    <span class="empty-icon">🏠</span>
                                    <h3>Sin visitantes activos</h3>
                                    <p>No hay visitantes dentro del recinto en este momento.</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- === USUARIOS PENDIENTES (Solo Admin) === -->
                <c:if test="${sessionScope.usuarioRol == 'ADMIN' && not empty usuariosPendientes && usuariosPendientes.size() > 0}">
                    <div class="card animate-fade">
                        <div class="card-header">
                            <h2>⏳ Usuarios Pendientes de Aprobación</h2>
                            <a href="${pageContext.request.contextPath}/users/manage" class="btn btn-outline btn-sm">
                                Gestionar
                            </a>
                        </div>
                        <div class="card-body no-padding">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Nombre</th>
                                        <th>Correo</th>
                                        <th>Empresa</th>
                                        <th>Fecha</th>
                                        <th>Acción</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="u" items="${usuariosPendientes}">
                                        <tr>
                                            <td><strong>${u.nombreCompleto}</strong></td>
                                            <td>${u.correo}</td>
                                            <td>${u.empresa}</td>
                                            <td>${u.fechaRegistro}</td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/users/approve?id=${u.id}"
                                                   class="btn btn-success btn-sm"
                                                   onclick="return confirm('¿Aprobar a ${u.nombreCompleto}?')">
                                                    ✅ Aprobar
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>
            </div>
        </main>
    </div>

    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
