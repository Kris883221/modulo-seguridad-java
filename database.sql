CREATE DATABASE IF NOT EXISTS seguridad_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE seguridad_db;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO usuarios (usuario, contrasena, nombre_completo, activo) VALUES
    ('admin', 'Admin1234!', 'Administrador del Sistema', 1),
    ('juan.perez', 'Clave2026*', 'Juan Pérez', 1),
    ('maria.lopez', 'Segura99#', 'María López', 1)
ON DUPLICATE KEY UPDATE
    contrasena = VALUES(contrasena),
    nombre_completo = VALUES(nombre_completo),
    activo = VALUES(activo);
