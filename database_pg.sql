-- Base de datos PostgreSQL 17: seguridad_db
-- Crear primero si no existe:
--   createdb -U postgres seguridad_db
--   psql -U postgres -d seguridad_db -f database_pg.sql

CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    activo SMALLINT NOT NULL DEFAULT 1,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO usuarios (usuario, contrasena, nombre_completo, activo) VALUES
    ('admin', 'Admin1234!', 'Administrador del Sistema', 1),
    ('juan.perez', 'Clave2026*', 'Juan Pérez', 1),
    ('maria.lopez', 'Segura99#', 'María López', 1)
ON CONFLICT (usuario) DO UPDATE SET
    contrasena = EXCLUDED.contrasena,
    nombre_completo = EXCLUDED.nombre_completo,
    activo = EXCLUDED.activo;
