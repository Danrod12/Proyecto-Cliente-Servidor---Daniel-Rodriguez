-- ============================================================
-- YyHarrington - Base de datos del Proyecto
-- Curso: Programación Cliente Servidor
-- Grupo: 1
-- Autor: Daniel Rodriguez
-- ============================================================

CREATE DATABASE IF NOT EXISTS dbpcs
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE dbpcs;

-- Usuarios heredados del Avance 1, con los campos de rol y estado del Avance 2.
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    puesto VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    clave VARCHAR(64) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO',
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT chk_usuario_rol
        CHECK (rol IN ('ADMINISTRADOR', 'USUARIO'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bitacora_acceso (
    id_bitacora INT AUTO_INCREMENT PRIMARY KEY,
    correo VARCHAR(150) NOT NULL,
    resultado TINYINT(1) NOT NULL,
    fecha_hora DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS servicio (
    id_servicio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_servicio_precio CHECK (precio > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedido (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    fecha DATE NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT chk_pedido_total CHECK (total > 0),
    CONSTRAINT chk_pedido_estado CHECK (estado IN ('PENDIENTE', 'COMPLETADO')),
    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Actualiza también una base que ya tenía la tabla pedido sin la columna estado.
SET @sql_estado_pedido = (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE pedido ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT ''PENDIENTE'', ADD CONSTRAINT chk_pedido_estado CHECK (estado IN (''PENDIENTE'', ''COMPLETADO''))',
        'SELECT ''La columna estado de pedido ya existe'''
    )
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'pedido'
      AND column_name = 'estado'
);
PREPARE stmt_estado_pedido FROM @sql_estado_pedido;
EXECUTE stmt_estado_pedido;
DEALLOCATE PREPARE stmt_estado_pedido;

CREATE TABLE IF NOT EXISTS detalle_pedido (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_servicio INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT uq_detalle_pedido_servicio UNIQUE (id_pedido, id_servicio),
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio_unitario > 0),
    CONSTRAINT fk_detalle_pedido
        FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detalle_servicio
        FOREIGN KEY (id_servicio) REFERENCES servicio(id_servicio)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Usuarios de prueba. Las contraseñas se procesan con SHA-256(password + salt).
-- Administrador: admin@yyharrington.cr / Admin123*
-- Usuario: usuario@yyharrington.cr / Usuario123*
INSERT IGNORE INTO usuario
    (nombre, telefono, puesto, correo, clave, salt, rol, activo)
VALUES
    ('Administrador de prueba', '88880001', 'Administrador',
     'admin@yyharrington.cr',
     '87822b6b4271b8a9220ecc916048869c6a858050e59fedfdc383544d3a8d40f7',
     'Ad123', 'ADMINISTRADOR', 1),
    ('Usuario de prueba', '88880002', 'Asistente',
     'usuario@yyharrington.cr',
     '51f9939cd306bc4ea4f527c13a17c00e0b35de84512592113f8fdf8b2eb22cdd',
     'Us123', 'USUARIO', 1);

-- Diez clientes de prueba.
INSERT IGNORE INTO cliente (id_cliente, nombre, telefono, correo) VALUES
    (1, 'Margaret Solano', '88881101', 'margaret@example.com'),
    (2, 'Carlos Vargas', '88881102', 'carlos.vargas@example.com'),
    (3, 'Andrea Mora', '88881103', 'andrea.mora@example.com'),
    (4, 'Daniela Rojas', '88881104', 'daniela.rojas@example.com'),
    (5, 'Luis Jiménez', '88881105', 'luis.jimenez@example.com'),
    (6, 'Sofía Castro', '88881106', 'sofia.castro@example.com'),
    (7, 'Pablo Méndez', '88881107', 'pablo.mendez@example.com'),
    (8, 'Valeria León', '88881108', 'valeria.leon@example.com'),
    (9, 'Esteban Arias', '88881109', 'esteban.arias@example.com'),
    (10, 'Camila Navarro', '88881110', 'camila.navarro@example.com');

-- Diez servicios de prueba.
INSERT IGNORE INTO servicio (id_servicio, nombre, descripcion, precio) VALUES
    (1, 'Consultoría empresarial', 'Asesoría para procesos y gestión del negocio', 35000.00),
    (2, 'Soporte técnico', 'Atención y soporte para equipos y sistemas', 18000.00),
    (3, 'Capacitación', 'Capacitación para equipos de trabajo', 25000.00),
    (4, 'Gestión de proyectos', 'Planificación y seguimiento de proyectos', 42000.00),
    (5, 'Análisis de procesos', 'Revisión y propuesta de mejora de procesos', 30000.00),
    (6, 'Gestión documental', 'Organización de documentos empresariales', 16000.00),
    (7, 'Asesoría financiera', 'Orientación para control y planificación financiera', 38000.00),
    (8, 'Mantenimiento preventivo', 'Mantenimiento programado de equipos', 22000.00),
    (9, 'Implementación de software', 'Configuración e implementación de herramientas', 55000.00),
    (10, 'Diagnóstico empresarial', 'Evaluación inicial de necesidades del negocio', 20000.00);

-- Tres pedidos completos de prueba; el tercero tiene dos líneas de detalle.
INSERT IGNORE INTO pedido (id_pedido, id_cliente, fecha, total) VALUES
    (1, 1, '2026-11-20', 70000.00),
    (2, 2, '2026-11-21', 36000.00),
    (3, 3, '2026-11-22', 67000.00);

INSERT IGNORE INTO detalle_pedido
    (id_detalle, id_pedido, id_servicio, cantidad, precio_unitario)
VALUES
    (1, 1, 1, 2, 35000.00),
    (2, 2, 2, 2, 18000.00),
    (3, 3, 3, 1, 25000.00),
    (4, 3, 4, 1, 42000.00);

-- Consultas para comprobar la carga de datos de prueba.
SELECT id, nombre, correo, rol, activo FROM usuario ORDER BY id;
SELECT COUNT(*) AS total_clientes FROM cliente;
SELECT COUNT(*) AS total_servicios FROM servicio;
SELECT COUNT(*) AS total_pedidos FROM pedido;
SELECT COUNT(*) AS total_detalles FROM detalle_pedido;
