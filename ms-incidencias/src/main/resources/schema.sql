-- ============================================================================
-- ms-incidencias · MySQL 8 · Idempotente (se ejecuta en cada arranque)
-- ============================================================================

-- Incidencias (HU04-HU06, HU10-HU12)
CREATE TABLE IF NOT EXISTS incidencia (
    id_incidencia       BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo_equipo       VARCHAR(30)  NOT NULL,
    problema            VARCHAR(300) NOT NULL,
    usuario_responsable VARCHAR(150) NOT NULL,
    area                VARCHAR(100),
    medio_reporte       VARCHAR(20)  NOT NULL,
    fecha_registro      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_registrado_por   BIGINT       NOT NULL,   -- id de usuario en ms-acceso (sin FK: otra BD)
    id_tecnico          BIGINT,                  -- id de usuario en ms-acceso (sin FK: otra BD)
    fecha_asignacion    DATETIME,
    estado              VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
    ubicacion_equipo    VARCHAR(30)  NOT NULL DEFAULT 'OFICINA_USUARIO',
    fecha_traslado      DATETIME,
    fecha_solucion      DATETIME,
    INDEX idx_incidencia_tecnico (id_tecnico),
    INDEX idx_incidencia_equipo (codigo_equipo)
);

-- Auditoría (en MySQL no hay esquema "auditoria": se usa el prefijo auditoria_)
CREATE TABLE IF NOT EXISTS auditoria_evento (
    id_evento          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre_esquema     VARCHAR(100) NOT NULL,
    nombre_tabla       VARCHAR(100) NOT NULL,
    id_registro        VARCHAR(150) NOT NULL,
    id_usuario         BIGINT       NOT NULL,
    modulo             VARCHAR(100),
    operacion          VARCHAR(30)  NOT NULL,
    fecha_evento       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ip_origen          VARCHAR(45),              -- texto (MySQL no tiene tipo INET)
    metodo_http        VARCHAR(10),
    endpoint           VARCHAR(500),
    codigo_http        INT,
    resultado          VARCHAR(30)  NOT NULL,
    motivo             VARCHAR(500),
    id_interaccion     CHAR(36),                 -- UUID como texto
    version_aplicacion VARCHAR(50),
    CONSTRAINT chk_resultado CHECK (resultado IN ('SUCCESS', 'FAILURE')),
    INDEX idx_evento_tabla_registro (nombre_esquema, nombre_tabla, id_registro, fecha_evento),
    INDEX idx_evento_usuario (id_usuario, fecha_evento)
);

CREATE TABLE IF NOT EXISTS auditoria_cambio (
    id_cambio      BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_evento      BIGINT       NOT NULL,
    nombre_campo   VARCHAR(150) NOT NULL,
    valor_anterior TEXT,
    valor_nuevo    TEXT,
    CONSTRAINT fk_cambio_evento FOREIGN KEY (id_evento) REFERENCES auditoria_evento (id_evento)
);