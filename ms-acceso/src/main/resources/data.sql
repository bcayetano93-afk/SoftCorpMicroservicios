-- Datos iniciales. Idempotente (ON CONFLICT DO NOTHING / WHERE NOT EXISTS).

-- Roles
INSERT INTO rol (codigo, descripcion) VALUES
    ('JEFE', 'Jefe del área'),
    ('TECNICO', 'Técnico'),
    ('SISTEMAS', 'Personal de sistemas')
ON CONFLICT DO NOTHING;

-- Módulos con orden_opcion
INSERT INTO modulo (descripcion, url, orden_opcion) VALUES
    ('Registro de incidencias', 'registrar-incidencia', 1),
    ('Asignación de técnicos', 'asignar-incidencia', 2),
    ('Mis tareas', 'mis-tareas', 3),
    ('Solicitud de repuestos', 'solicitar-repuesto', 4),
    ('Informe técnico', 'informe-tecnico', 5),
    ('Diccionario de fallas', 'diccionario-fallas', 6),
    ('Reportes', 'reportes', 7),
    ('Historial de equipos', 'historial-equipos', 8)
ON CONFLICT DO NOTHING;

-- Permisos por rol
INSERT INTO rol_modulo (id_rol, id_mod)
SELECT r.id_rol, m.id_mod FROM rol r, modulo m
WHERE r.codigo = 'JEFE'
  AND m.url IN ('registrar-incidencia', 'asignar-incidencia', 'reportes', 'historial-equipos')
ON CONFLICT DO NOTHING;

INSERT INTO rol_modulo (id_rol, id_mod)
SELECT r.id_rol, m.id_mod FROM rol r, modulo m
WHERE r.codigo = 'TECNICO'
  AND m.url IN ('registrar-incidencia', 'mis-tareas', 'solicitar-repuesto', 'informe-tecnico',
                'diccionario-fallas', 'historial-equipos')
ON CONFLICT DO NOTHING;

INSERT INTO rol_modulo (id_rol, id_mod)
SELECT r.id_rol, m.id_mod FROM rol r, modulo m
WHERE r.codigo = 'SISTEMAS'
  AND m.url IN ('registrar-incidencia', 'historial-equipos')
ON CONFLICT DO NOTHING;

-- Personas y Usuarios de prueba
-- jefe@sc.pe / jefe123 | tecnico@sc.pe / tecnico123 | atorres@sc.pe / tecnico123 | crojas@sc.pe / tecnico123 | sistemas@sc.pe / sistemas123
INSERT INTO persona (nombres, apellido_paterno, apellido_materno, num_documento, telefono) VALUES
    ('Jorge', 'García', 'López', '10000001', '999000001'),
    ('Luis', 'Mendoza', 'Rojas', '10000002', '999000002'),
    ('Carla', 'Ríos', 'Vega', '10000003', '999000003'),
    ('Ana', 'Torres', 'Ruiz', '10000004', '999000004'),
    ('Carlos', 'Rojas', 'Paz', '10000005', '999000005')
ON CONFLICT DO NOTHING;

INSERT INTO usuario (username, password, id_persona, id_rol, limite_atencion)
SELECT 'jefe@sc.pe', '$2a$10$nozLHOxUONQdaU/icaZJs.sjYDlP7muohdxDdOdS5AZFmyB02Q.iu', p.id_persona, r.id_rol, 0
FROM persona p, rol r WHERE p.num_documento = '10000001' AND r.codigo = 'JEFE'
ON CONFLICT DO NOTHING;

INSERT INTO usuario (username, password, id_persona, id_rol, limite_atencion)
SELECT 'tecnico@sc.pe', '$2a$10$OArvWTFLgGxuczx8ov1VDei/iCok3Oxl1pzxGo5Joj7PtwZ2xevI6', p.id_persona, r.id_rol, 5
FROM persona p, rol r WHERE p.num_documento = '10000002' AND r.codigo = 'TECNICO'
ON CONFLICT DO NOTHING;

INSERT INTO usuario (username, password, id_persona, id_rol, limite_atencion)
SELECT 'sistemas@sc.pe', '$2a$10$tZJNvoTMCZL6SN1Uv3hl/uu83wyV5egkVZvnqyuSdoIX7RvOJnz9e', p.id_persona, r.id_rol, 0
FROM persona p, rol r WHERE p.num_documento = '10000003' AND r.codigo = 'SISTEMAS'
ON CONFLICT DO NOTHING;

INSERT INTO usuario (username, password, id_persona, id_rol, limite_atencion)
SELECT 'atorres@sc.pe', '$2a$10$OArvWTFLgGxuczx8ov1VDei/iCok3Oxl1pzxGo5Joj7PtwZ2xevI6', p.id_persona, r.id_rol, 3
FROM persona p, rol r WHERE p.num_documento = '10000004' AND r.codigo = 'TECNICO'
ON CONFLICT DO NOTHING;

INSERT INTO usuario (username, password, id_persona, id_rol, limite_atencion)
SELECT 'crojas@sc.pe', '$2a$10$OArvWTFLgGxuczx8ov1VDei/iCok3Oxl1pzxGo5Joj7PtwZ2xevI6', p.id_persona, r.id_rol, 2
FROM persona p, rol r WHERE p.num_documento = '10000005' AND r.codigo = 'TECNICO'
ON CONFLICT DO NOTHING;
