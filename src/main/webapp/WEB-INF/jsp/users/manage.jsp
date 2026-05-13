<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ContALL - Gestión de Usuarios</title>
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
                    <a href="${pageContext.request.contextPath}/users/manage" class="nav-link active"><span class="nav-icon">⚙️</span> Gestión de Usuarios</a>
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
                    <h1>Gestión de Usuarios</h1>
                    <span class="breadcrumb">Administración / Usuarios del sistema</span>
                </div>
            </div>

            <div class="content-body">
                <!-- Mensajes -->
                <c:if test="${param.msg == 'created'}">
                    <div class="alert alert-success"><span>✅</span> Usuario creado correctamente.</div>
                </c:if>
                <c:if test="${param.msg == 'approved'}">
                    <div class="alert alert-success"><span>✅</span> Usuario aprobado correctamente.</div>
                </c:if>
                <c:if test="${param.msg == 'deleted'}">
                    <div class="alert alert-success"><span>✅</span> Usuario eliminado correctamente.</div>
                </c:if>
                <c:if test="${param.error == 'missing_fields'}">
                    <div class="alert alert-error"><span>⚠️</span> Complete todos los campos del formulario.</div>
                </c:if>
                <c:if test="${param.error == 'password_mismatch'}">
                    <div class="alert alert-error"><span>⚠️</span> Las contraseñas no coinciden.</div>
                </c:if>
                <c:if test="${param.error == 'email_exists'}">
                    <div class="alert alert-error"><span>⚠️</span> Ya existe un usuario con ese correo electrónico.</div>
                </c:if>
                <c:if test="${param.error == 'register_failed'}">
                    <div class="alert alert-error"><span>⚠️</span> No se pudo crear el usuario. Intente nuevamente.</div>
                </c:if>
                <c:if test="${param.error == 'invalid_code'}">
                    <div class="alert alert-error"><span>⚠️</span> Código de verificación inválido.</div>
                </c:if>

                <!-- CREAR USUARIO NUEVO -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>➕ Crear Nuevo Usuario</h2>
                        <span style="color:var(--text-muted); font-size:0.85rem;">
                            El usuario se crea con rol OPERADOR y queda activo inmediato.
                        </span>
                    </div>
                    <div class="card-body">
                        <form method="POST" action="${pageContext.request.contextPath}/users/create">
                            <div class="form-row">
                                <div class="form-group">
                                    <label for="nombre">Nombre completo</label>
                                    <input type="text" id="nombre" name="nombre" placeholder="Nombre completo" required>
                                </div>
                                <div class="form-group">
                                    <label for="correo">Correo electrónico</label>
                                    <input type="email" id="correo" name="correo" placeholder="correo@dominio.com" required>
                                </div>
                            </div>
                            <div class="form-row">
                                <div class="form-group">
                                    <label for="password">Contraseña</label>
                                    <input type="password" id="password" name="password" placeholder="Contraseña" required>
                                </div>
                                <div class="form-group">
                                    <label for="confirmPassword">Confirmar contraseña</label>
                                    <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Repetir contraseña" required>
                                </div>
                            </div>
                            <div class="form-row">
                                <div class="form-group">
                                    <label for="telefono">Teléfono</label>
                                    <input type="text" id="telefono" name="telefono" placeholder="Teléfono" required>
                                </div>
                                <div class="form-group">
                                    <label for="empresa">Empresa</label>
                                    <input type="text" id="empresa" name="empresa" placeholder="Empresa" required>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-success btn-sm">Crear usuario</button>
                        </form>
                    </div>
                </div>

                <!-- USUARIOS PENDIENTES -->
                <c:if test="${not empty pendientes && pendientes.size() > 0}">
                    <div class="card animate-fade">
                        <div class="card-header">
                            <h2>⏳ Usuarios Pendientes de Aprobación (${pendientes.size()})</h2>
                        </div>
                        <div class="card-body no-padding">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Nombre</th>
                                        <th>Correo</th>
                                        <th>Teléfono</th>
                                        <th>Empresa</th>
                                        <th>Código</th>
                                        <th>Fecha</th>
                                        <th>Acciones</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="u" items="${pendientes}">
                                        <tr>
                                            <td><strong>${u.nombreCompleto}</strong></td>
                                            <td>${u.correo}</td>
                                            <td>${u.telefono}</td>
                                            <td>${u.empresa}</td>
                                            <td>
                                                <span style="font-family:monospace; color:var(--primary-light); font-weight:700; letter-spacing:2px;">
                                                    ${u.codigoVerificacion}
                                                </span>
                                            </td>
                                            <td>${u.fechaRegistro}</td>
                                            <td>
                                                <div class="actions-cell">
                                                    <a href="${pageContext.request.contextPath}/users/approve?id=${u.id}"
                                                       class="btn btn-success btn-sm"
                                                       onclick="return confirm('¿Aprobar a ${u.nombreCompleto}?')">
                                                        ✅ Aprobar
                                                    </a>
                                                    <a href="${pageContext.request.contextPath}/users/delete?id=${u.id}"
                                                       class="btn btn-danger btn-sm btn-delete">
                                                        🗑️
                                                    </a>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>

                <!-- APROBAR POR CÓDIGO -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>🔑 Aprobar por Código de Verificación</h2>
                    </div>
                    <div class="card-body">
                        <form method="POST" action="${pageContext.request.contextPath}/users/approve-code">
                            <div class="form-row">
                                <div class="form-group">
                                    <label for="userId">ID del Usuario</label>
                                    <input type="number" id="userId" name="userId"
                                           placeholder="ID del usuario" required>
                                </div>
                                <div class="form-group">
                                    <label for="codigo">Código de Verificación</label>
                                    <input type="text" id="codigo" name="codigo"
                                           placeholder="Ej: A1B2C3" required
                                           style="font-family:monospace; letter-spacing:3px; text-transform:uppercase;">
                                </div>
                            </div>
                            <button type="submit" class="btn btn-success btn-sm">✅ Verificar y Aprobar</button>
                        </form>
                    </div>
                </div>

                <!-- TODOS LOS USUARIOS -->
                <div class="card animate-fade">
                    <div class="card-header">
                        <h2>👤 Todos los Usuarios del Sistema</h2>
                        <span style="color:var(--text-muted); font-size:0.85rem;">
                            Total: ${usuarios.size()} usuarios
                        </span>
                    </div>
                    <div class="card-body no-padding">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Nombre</th>
                                    <th>Correo</th>
                                    <th>Empresa</th>
                                    <th>Rol</th>
                                    <th>Estado</th>
                                    <th>Fecha Registro</th>
                                    <th>Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="u" items="${usuarios}">
                                    <tr>
                                        <td>${u.id}</td>
                                        <td><strong>${u.nombreCompleto}</strong></td>
                                        <td>${u.correo}</td>
                                        <td>${u.empresa}</td>
                                        <td>
                                            <span class="status-badge ${u.rolNombre == 'ADMIN' ? 'status-inside' : 'status-active'}">
                                                ${u.rolNombre}
                                            </span>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${u.aprobado}">
                                                    <span class="status-badge status-active">
                                                        <span class="status-dot"></span> Aprobado
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="status-badge status-pending">
                                                        <span class="status-dot"></span> Pendiente
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>${u.fechaRegistro}</td>
                                        <td>
                                            <div class="actions-cell">
                                                <c:if test="${!u.aprobado}">
                                                    <a href="${pageContext.request.contextPath}/users/approve?id=${u.id}"
                                                       class="btn btn-success btn-sm"
                                                       onclick="return confirm('¿Aprobar a ${u.nombreCompleto}?')">✅</a>
                                                </c:if>
                                                <c:if test="${u.rolNombre != 'ADMIN'}">
                                                    <a href="${pageContext.request.contextPath}/users/delete?id=${u.id}"
                                                       class="btn btn-danger btn-sm btn-delete">🗑️</a>
                                                </c:if>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </main>
    </div>
    <script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
