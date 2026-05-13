/**
 * ContALL - JavaScript Principal
 * Validaciones de formularios, interacciones de UI y utilidades
 */

document.addEventListener('DOMContentLoaded', function () {

    // === Sidebar Toggle (Mobile) ===
    const sidebarToggle = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebarOverlay');

    if (sidebarToggle) {
        sidebarToggle.addEventListener('click', function () {
            sidebar.classList.toggle('active');
            overlay.classList.toggle('active');
        });
    }

    if (overlay) {
        overlay.addEventListener('click', function () {
            sidebar.classList.remove('active');
            overlay.classList.remove('active');
        });
    }

    // === Validación de formulario de Login ===
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', function (e) {
            const correo = document.getElementById('correo').value.trim();
            const password = document.getElementById('password').value;
            const terminos = document.getElementById('terminos');

            // Validar campos vacíos
            if (!correo || !password) {
                e.preventDefault();
                showAlert('Todos los campos son obligatorios.', 'error');
                return;
            }

            // Validar formato de correo
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(correo)) {
                e.preventDefault();
                showAlert('Ingrese un correo electrónico válido.', 'error');
                return;
            }

            // Validar checkbox de términos
            if (terminos && !terminos.checked) {
                e.preventDefault();
                showAlert('Debe aceptar los términos y condiciones.', 'error');
                return;
            }
        });
    }

    // === Validación de formulario de Registro ===
    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', function (e) {
            const nombre = document.getElementById('nombre').value.trim();
            const correo = document.getElementById('correo').value.trim();
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const telefono = document.getElementById('telefono').value.trim();
            const empresa = document.getElementById('empresa').value.trim();

            // Validar campos vacíos
            if (!nombre || !correo || !password || !confirmPassword || !telefono || !empresa) {
                e.preventDefault();
                showAlert('Todos los campos son obligatorios.', 'error');
                return;
            }

            // Validar formato de correo
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(correo)) {
                e.preventDefault();
                showAlert('Ingrese un correo electrónico válido.', 'error');
                return;
            }

            // Validar longitud de contraseña
            if (password.length < 6) {
                e.preventDefault();
                showAlert('La contraseña debe tener al menos 6 caracteres.', 'error');
                return;
            }

            // Validar que las contraseñas coincidan
            if (password !== confirmPassword) {
                e.preventDefault();
                showAlert('Las contraseñas no coinciden.', 'error');
                return;
            }
        });
    }

    // === Validación de formulario de Visitante ===
    const visitorForm = document.getElementById('visitorForm');
    if (visitorForm) {
        visitorForm.addEventListener('submit', function (e) {
            const nombre = document.getElementById('nombreVisitante').value.trim();
            const documento = document.getElementById('documento').value.trim();
            const persona = document.getElementById('personaVisitar').value.trim();

            if (!nombre || !documento || !persona) {
                e.preventDefault();
                showAlert('Nombre, documento y persona a visitar son obligatorios.', 'error');
                return;
            }
        });
    }

    // === Confirmaciones de eliminación ===
    document.querySelectorAll('.btn-delete').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            if (!confirm('¿Está seguro de que desea eliminar este registro? Esta acción no se puede deshacer.')) {
                e.preventDefault();
            }
        });
    });

    // === Auto-ocultar alertas después de 5 segundos ===
    document.querySelectorAll('.alert').forEach(function (alert) {
        setTimeout(function () {
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            setTimeout(function () {
                alert.remove();
            }, 300);
        }, 5000);
    });

    // === Búsqueda en tablas ===
    const searchInput = document.getElementById('tableSearch');
    if (searchInput) {
        searchInput.addEventListener('input', function () {
            const query = this.value.toLowerCase();
            const table = document.querySelector('.data-table');
            if (!table) return;

            const rows = table.querySelectorAll('tbody tr');
            rows.forEach(function (row) {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? '' : 'none';
            });
        });
    }

    // === Reloj en tiempo real (dashboard) ===
    const clockElement = document.getElementById('liveClock');
    if (clockElement) {
        function updateClock() {
            const now = new Date();
            const options = {
                weekday: 'long',
                year: 'numeric',
                month: 'long',
                day: 'numeric',
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit'
            };
            clockElement.textContent = now.toLocaleDateString('es-CO', options);
        }
        updateClock();
        setInterval(updateClock, 1000);
    }
});

/**
 * Muestra una alerta dinámica en la parte superior del formulario.
 * @param {string} message - Mensaje a mostrar
 * @param {string} type - Tipo: 'error', 'success', 'info', 'warning'
 */
function showAlert(message, type) {
    // Remover alertas existentes
    document.querySelectorAll('.alert-dynamic').forEach(function (a) { a.remove(); });

    const alert = document.createElement('div');
    alert.className = 'alert alert-' + type + ' alert-dynamic';

    const icons = {
        error: '⚠️',
        success: '✅',
        info: 'ℹ️',
        warning: '⚡'
    };

    alert.innerHTML = '<span>' + (icons[type] || '') + '</span> ' + message;

    // Insertar antes del primer formulario o al inicio del body
    const form = document.querySelector('form');
    if (form) {
        form.parentNode.insertBefore(alert, form);
    } else {
        document.body.prepend(alert);
    }

    // Auto-ocultar
    setTimeout(function () {
        alert.style.opacity = '0';
        alert.style.transform = 'translateY(-10px)';
        setTimeout(function () { alert.remove(); }, 300);
    }, 4000);
}
