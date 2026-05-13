<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Control de Entrada/Salida</title>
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
                    <a href="${pageContext.request.contextPath}/visitors/control" class="nav-link active"><span class="nav-icon">🚪</span> Control Entrada/Salida</a>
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
                    <h1>Control de Entrada/Salida</h1>
                    <span class="breadcrumb">Visitantes / Control en tiempo real</span>
                </div>
                <div class="header-actions">
                    <a href="${pageContext.request.contextPath}/visitors/register" class="btn btn-primary btn-sm">
                        ➕ Nuevo Ingreso
                    </a>
                </div>
            </div>

            <div class="content-body">
                <!-- Mensajes -->
                <c:if test="${param.msg == 'registered'}">
                    <div class="alert alert-success"><span>✅</span> Visitante registrado e ingreso creado.</div>
                </c:if>
                <c:if test="${param.msg == 'checkedin'}">
                    <div class="alert alert-success"><span>✅</span> Entrada registrada correctamente.</div>
                </c:if>
                <c:if test="${param.msg == 'checkedout'}">
                    <div class="alert alert-info"><span>👋</span> Salida registrada correctamente.</div>
                </c:if>

                <!-- VISITANTES ACTUALMENTE DENTRO -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>🟢 Visitantes Dentro del Recinto</h2>
                        <span style="color:var(--text-muted); font-size:0.85rem;">
                            ${activos.size()} personas actualmente dentro
                        </span>
                    </div>
                    <div class="card-body no-padding">
                        <c:choose>
                            <c:when test="${not empty activos && activos.size() > 0}">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>Visitante</th>
                                            <th>Documento</th>
                                            <th>Visita a</th>
                                            <th>Hora Entrada</th>
                                            <th>Registrado por</th>
                                            <th>Acción</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="reg" items="${activos}">
                                            <tr>
                                                <td><strong>${reg.visitanteNombre}</strong></td>
                                                <td>${reg.visitanteDocumento}</td>
                                                <td>${reg.personaVisitar}</td>
                                                <td>${reg.fechaEntrada}</td>
                                                <td>${reg.usuarioNombre}</td>
                                                <td>
                                                    <form method="POST" action="${pageContext.request.contextPath}/visitors/checkout"
                                                          style="display:inline;"
                                                          onsubmit="return confirm('¿Registrar salida de ${reg.visitanteNombre}?')">
                                                        <input type="hidden" name="registroId" value="${reg.id}">
                                                        <button type="submit" class="btn btn-warning btn-sm">
                                                            🚪 Registrar Salida
                                                        </button>
                                                    </form>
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
                                    <p>No hay visitantes dentro del recinto actualmente.</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- RE-INGRESO DE VISITANTE EXISTENTE -->
                <c:if test="${not empty visitantesDisponibles && visitantesDisponibles.size() > 0}">
                    <div class="card animate-fade">
                        <div class="card-header">
                            <h2>🔄 Re-ingreso de Visitante Existente</h2>
                        </div>
                        <div class="card-body">
                            <form method="POST" action="${pageContext.request.contextPath}/visitors/checkin">
                                <div class="form-row">
                                    <div class="form-group">
                                        <label for="visitanteId">Seleccionar Visitante</label>
                                        <select id="visitanteId" name="visitanteId" required>
                                            <option value="">-- Seleccione un visitante --</option>
                                            <c:forEach var="v" items="${visitantesDisponibles}">
                                                <option value="${v.id}">${v.nombre} - ${v.documento}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label for="observaciones">Observaciones</label>
                                        <input type="text" id="observaciones" name="observaciones"
                                               placeholder="Observaciones opcionales">
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-success btn-sm">
                                    ✅ Registrar Entrada
                                </button>
                            </form>
                        </div>
                    </div>
                </c:if>

                <!-- HISTORIAL COMPLETO -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>📋 Historial de Entradas/Salidas</h2>
                        <div class="form-group" style="margin:0;">
                            <input type="text" id="tableSearch" placeholder="🔍 Buscar..."
                                   style="padding:8px 12px; width:200px;">
                        </div>
                    </div>
                    <div class="card-body no-padding">
                        <c:choose>
                            <c:when test="${not empty registros && registros.size() > 0}">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Visitante</th>
                                            <th>Documento</th>
                                            <th>Entrada</th>
                                            <th>Salida</th>
                                            <th>Estado</th>
                                            <th>Observaciones</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="reg" items="${registros}">
                                            <tr>
                                                <td>${reg.id}</td>
                                                <td><strong>${reg.visitanteNombre}</strong></td>
                                                <td>${reg.visitanteDocumento}</td>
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
                                                <td>${reg.observaciones}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:when>
                            <c:otherwise>
                                <div class="empty-state">
                                    <span class="empty-icon">📋</span>
                                    <h3>Sin registros</h3>
                                    <p>Aún no hay registros de entrada/salida.</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </main>
    </div>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
