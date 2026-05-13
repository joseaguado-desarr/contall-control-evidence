<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Reportes</title>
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
                    <a href="${pageContext.request.contextPath}/visitors/list" class="nav-link"><span class="nav-icon">👥</span> Lista de Visitantes</a>
                    <a href="${pageContext.request.contextPath}/visitors/control" class="nav-link"><span class="nav-icon">🚪</span> Control Entrada/Salida</a>
                </div>
                <div class="nav-section">
                    <div class="nav-section-title">Administración</div>
                    <c:if test="${sessionScope.usuarioRol == 'ADMIN'}">
                        <a href="${pageContext.request.contextPath}/users/manage" class="nav-link"><span class="nav-icon">⚙️</span> Gestión de Usuarios</a>
                    </c:if>
                    <a href="${pageContext.request.contextPath}/reports" class="nav-link active"><span class="nav-icon">📈</span> Reportes</a>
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
                    <h1>Reportes</h1>
                    <span class="breadcrumb">Administración / Reportes de visitantes</span>
                </div>
            </div>

            <div class="content-body">
                <!-- FILTRO DE FECHAS -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>📅 Filtrar por Rango de Fechas</h2>
                    </div>
                    <div class="card-body">
                        <form method="GET" action="${pageContext.request.contextPath}/reports">
                            <div class="form-row">
                                <div class="form-group">
                                    <label for="fechaInicio">Fecha Inicio</label>
                                    <input type="date" id="fechaInicio" name="fechaInicio"
                                           value="${fechaInicio}" required>
                                </div>
                                <div class="form-group">
                                    <label for="fechaFin">Fecha Fin</label>
                                    <input type="date" id="fechaFin" name="fechaFin"
                                           value="${fechaFin}" required>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary btn-sm">
                                🔍 Generar Reporte
                            </button>
                        </form>
                    </div>
                </div>

                <!-- RESULTADOS -->
                <c:if test="${not empty registros}">
                    <div class="card animate-fade">
                        <div class="card-header">
                            <h2>📊 Resultados del Reporte</h2>
                            <span style="color:var(--text-muted); font-size:0.85rem;">
                                ${totalResultados} registros encontrados
                                (${fechaInicio} → ${fechaFin})
                            </span>
                        </div>
                        <div class="card-body no-padding">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Visitante</th>
                                        <th>Documento</th>
                                        <th>Visita a</th>
                                        <th>Entrada</th>
                                        <th>Salida</th>
                                        <th>Estado</th>
                                        <th>Registrado por</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="reg" items="${registros}">
                                        <tr>
                                            <td>${reg.id}</td>
                                            <td><strong>${reg.visitanteNombre}</strong></td>
                                            <td>${reg.visitanteDocumento}</td>
                                            <td>${reg.personaVisitar}</td>
                                            <td>${reg.fechaEntrada}</td>
                                            <td>${reg.fechaSalida != null ? reg.fechaSalida : '—'}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${reg.estado == 'DENTRO'}">
                                                        <span class="status-badge status-inside">
                                                            <span class="status-dot"></span> Dentro
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="status-badge status-active">
                                                            <span class="status-dot"></span> Salió
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>${reg.usuarioNombre}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>

                <!-- ESTADO VACÍO (CUANDO NO HAY FILTRO) -->
                <c:if test="${empty registros && empty fechaInicio}">
                    <div class="card animate-fade">
                        <div class="card-body">
                            <div class="empty-state">
                                <span class="empty-icon">📈</span>
                                <h3>Seleccione un rango de fechas</h3>
                                <p>Use el filtro de arriba para generar un reporte de ingresos y salidas.</p>
                            </div>
                        </div>
                    </div>
                </c:if>

                <!-- SIN RESULTADOS -->
                <c:if test="${empty registros && not empty fechaInicio}">
                    <div class="card animate-fade">
                        <div class="card-body">
                            <div class="empty-state">
                                <span class="empty-icon">🔍</span>
                                <h3>Sin resultados</h3>
                                <p>No se encontraron registros para el rango ${fechaInicio} → ${fechaFin}.</p>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </main>
    </div>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
