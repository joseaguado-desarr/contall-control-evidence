-- ============================================================
-- ContALL - Base de Datos para Control de Acceso y Visitantes
-- Ejecutar este script en phpMyAdmin
-- ============================================================

-- Crear la base de datos
CREATE DATABASE IF NOT EXISTS contall_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE contall_db;

-- ============================================================
-- Tabla: roles
-- Almacena los roles del sistema
-- ============================================================
CREATE TABLE IF NOT EXISTS roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: usuarios
-- Almacena los usuarios registrados en el sistema
-- ============================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    empresa VARCHAR(150),
    rol_id INT NOT NULL DEFAULT 2,
    codigo_verificacion VARCHAR(10),
    aprobado TINYINT(1) NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso TIMESTAMP NULL,
    CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: visitantes
-- Almacena los datos de visitantes registrados
-- ============================================================
CREATE TABLE IF NOT EXISTS visitantes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    documento VARCHAR(50) NOT NULL,
    persona_visitar VARCHAR(150) NOT NULL,
    motivo VARCHAR(255),
    usuario_registro_id INT NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_visitante_usuario FOREIGN KEY (usuario_registro_id) REFERENCES usuarios(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- Tabla: registros_ingreso
-- Registra las entradas y salidas de visitantes
-- ============================================================
CREATE TABLE IF NOT EXISTS registros_ingreso (
    id INT AUTO_INCREMENT PRIMARY KEY,
    visitante_id INT NOT NULL,
    usuario_id INT NOT NULL,
    fecha_entrada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_salida TIMESTAMP NULL,
    observaciones TEXT,
    estado ENUM('DENTRO', 'FUERA') DEFAULT 'DENTRO',
    CONSTRAINT fk_ingreso_visitante FOREIGN KEY (visitante_id) REFERENCES visitantes(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ingreso_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- Datos iniciales
-- ============================================================

-- Insertar roles
INSERT INTO roles (nombre, descripcion) VALUES
    ('ADMIN', 'Administrador del sistema con acceso completo'),
    ('OPERADOR', 'Operador con acceso a registro de visitantes');

-- Insertar usuario administrador por defecto
-- Contraseña: Admin123! (hash BCrypt)
INSERT INTO usuarios (nombre_completo, correo, password_hash, telefono, empresa, rol_id, codigo_verificacion, aprobado, activo)
VALUES (
    'Administrador ContALL',
    'aguadojose20@gmail.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    '0000000000',
    'ContALL Sistema',
    1,
    'ADMIN01',
    1,
    1
);

-- ============================================================
-- Índices adicionales para optimización
-- ============================================================
CREATE INDEX idx_visitante_documento ON visitantes(documento);
CREATE INDEX idx_ingreso_fecha ON registros_ingreso(fecha_entrada);
CREATE INDEX idx_ingreso_estado ON registros_ingreso(estado);
CREATE INDEX idx_usuario_correo ON usuarios(correo);
