<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Lista de Visitantes</title>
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
                    <h1>Lista de Visitantes</h1>
                    <span class="breadcrumb">Visitantes / Listado completo</span>
                </div>
                <div class="header-actions">
                    <div class="form-group" style="margin:0;">
                        <input type="text" id="tableSearch" placeholder="🔍 Buscar visitante..."
                               style="padding:10px 14px; width:250px;">
                    </div>
                    <a href="${pageContext.request.contextPath}/visitors/register" class="btn btn-primary btn-sm">➕ Nuevo</a>
                </div>
            </div>

            <div class="content-body">
                <!-- Mensaje de éxito -->
                <c:if test="${param.msg == 'deleted'}">
                    <div class="alert alert-success"><span>✅</span> Visitante eliminado correctamente.</div>
                </c:if>
                <c:if test="${param.msg == 'updated'}">
                    <div class="alert alert-success"><span>✅</span> Visitante actualizado correctamente.</div>
                </c:if>

                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>👥 Todos los Visitantes</h2>
                        <span style="color:var(--text-muted); font-size:0.85rem;">
                            Total: ${visitantes.size()} registros
                        </span>
                    </div>
                    <div class="card-body no-padding">
                        <c:choose>
                            <c:when test="${not empty visitantes && visitantes.size() > 0}">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Nombre</th>
                                            <th>Documento</th>
                                            <th>Visita a</th>
                                            <th>Motivo</th>
                                            <th>Registrado por</th>
                                            <th>Fecha</th>
                                            <th>Acciones</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="v" items="${visitantes}">
                                            <tr>
                                                <td>${v.id}</td>
                                                <td><strong>${v.nombre}</strong></td>
                                                <td>${v.documento}</td>
                                                <td>${v.personaVisitar}</td>
                                                <td>${v.motivo}</td>
                                                <td>${v.usuarioRegistroNombre}</td>
                                                <td>${v.fechaRegistro}</td>
                                                <td>
                                                    <div class="actions-cell">
                                                        <a href="${pageContext.request.contextPath}/visitors/edit?id=${v.id}"
                                                           class="btn btn-outline btn-sm" title="Editar">✏️</a>
                                                        <a href="${pageContext.request.contextPath}/visitors/delete?id=${v.id}"
                                                           class="btn btn-danger btn-sm btn-delete" title="Eliminar">🗑️</a>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:when>
                            <c:otherwise>
                                <div class="empty-state">
                                    <span class="empty-icon">👥</span>
                                    <h3>No hay visitantes registrados</h3>
                                    <p>Comience registrando su primer visitante.</p>
                                    <a href="${pageContext.request.contextPath}/visitors/register" class="btn btn-primary btn-sm" style="margin-top:15px;">
                                        ➕ Registrar Visitante
                                    </a>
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
