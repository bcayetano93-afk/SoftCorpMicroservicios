-- ============================================================================
-- ms-soporte · MariaDB 11 · Idempotente (se ejecuta en cada arranque)
-- MariaDB es compatible con la sintaxis de MySQL (AUTO_INCREMENT, DATETIME, INSERT IGNORE...).
--
-- id_incidencia, id_tecnico e id_autor son ids de OTROS microservicios (ms-incidencias y ms-acceso):
-- se guardan como números SIN clave foránea, porque esas tablas viven en otras bases de datos.
-- La integridad la valida el código (Feign) antes de guardar.
-- ============================================================================

-- HU07: solicitudes de repuesto
CREATE TABLE IF NOT EXISTS solicitud_repuesto (
    id_solicitud     BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_incidencia    BIGINT       NOT NULL,              -- incidencia en ms-incidencias (sin FK)
    id_tecnico       BIGINT       NOT NULL,              -- usuario en ms-acceso (sin FK)
    codigo_repuesto  VARCHAR(30)  NOT NULL,
    nombre_repuesto  VARCHAR(150) NOT NULL,
    cantidad         INT          NOT NULL DEFAULT 1,
    justificacion    VARCHAR(300) NOT NULL,
    trasladar_equipo BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_traslado   DATETIME,
    estado           VARCHAR(20)  NOT NULL DEFAULT 'SOLICITADO',   -- SOLICITADO | RECIBIDO | RECHAZADO
    fecha_solicitud  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_respuesta  DATETIME,
    INDEX idx_solicitud_incidencia (id_incidencia),
    INDEX idx_solicitud_estado (estado)
);

-- HU08: informe técnico (uno por incidencia: UNIQUE)
CREATE TABLE IF NOT EXISTS informe_tecnico (
    id_informe        BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_incidencia     BIGINT       NOT NULL UNIQUE,      -- incidencia en ms-incidencias (sin FK)
    id_tecnico        BIGINT       NOT NULL,             -- usuario en ms-acceso (sin FK)
    diagnostico       VARCHAR(500) NOT NULL,
    solucion_aplicada VARCHAR(500) NOT NULL,
    piezas_cambiadas  VARCHAR(300),
    lugar_solucion    VARCHAR(30)  NOT NULL,             -- OFICINA_USUARIO | AREA_SOPORTE
    fecha_informe     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- HU09: diccionario de fallas
CREATE TABLE IF NOT EXISTS diccionario_falla (
    id_falla       BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    codigo_falla   VARCHAR(20)  NOT NULL UNIQUE,
    titulo         VARCHAR(150) NOT NULL,
    categoria      VARCHAR(40)  NOT NULL,                -- HARDWARE | SOFTWARE | RED | IMPRESORA | SISTEMA_OPERATIVO | OTRO
    sintomas       VARCHAR(500) NOT NULL,
    causa_probable VARCHAR(400) NOT NULL,
    solucion       VARCHAR(800) NOT NULL,
    id_autor       BIGINT       NOT NULL,                -- usuario en ms-acceso (sin FK)
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME,
    INDEX idx_falla_categoria (categoria)
);

-- Auditoría (igual que en ms-incidencias: sin esquema "auditoria", con prefijo auditoria_)
CREATE TABLE IF NOT EXISTS auditoria_evento (
    id_evento          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre_esquema     VARCHAR(100) NOT NULL,
    nombre_tabla       VARCHAR(100) NOT NULL,
    id_registro        VARCHAR(150) NOT NULL,
    id_usuario         BIGINT       NOT NULL,
    modulo             VARCHAR(100),
    operacion          VARCHAR(30)  NOT NULL,
    fecha_evento       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ip_origen          VARCHAR(45),
    metodo_http        VARCHAR(10),
    endpoint           VARCHAR(500),
    codigo_http        INT,
    resultado          VARCHAR(30)  NOT NULL,
    motivo             VARCHAR(500),
    id_interaccion     CHAR(36),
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
    CONSTRAINT fk_cambio_evento FOREIGN KEY (id_evento) REFERENCES auditoria_evento (id_evento)   -- FK interna: misma BD
);
