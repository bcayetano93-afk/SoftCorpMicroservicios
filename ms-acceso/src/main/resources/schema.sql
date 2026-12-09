-- 1. MÓDULO DE ACCESO
CREATE TABLE IF NOT EXISTS rol (
    id_rol      SERIAL PRIMARY KEY,
    codigo      VARCHAR(20)  NOT NULL UNIQUE,
    descripcion VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS modulo (
    id_mod       SERIAL PRIMARY KEY,
    descripcion  VARCHAR(100) NOT NULL UNIQUE,
    url          VARCHAR(100) NOT NULL UNIQUE,
    activo       CHAR(1)      NOT NULL DEFAULT 'S',
    orden_opcion INTEGER      NOT NULL DEFAULT 1
);


CREATE TABLE IF NOT EXISTS rol_modulo (
    id_rol INTEGER NOT NULL REFERENCES rol (id_rol),
    id_mod INTEGER NOT NULL REFERENCES modulo (id_mod),
    PRIMARY KEY (id_rol, id_mod)
);

CREATE TABLE IF NOT EXISTS persona (
    id_persona       BIGSERIAL PRIMARY KEY,
    nombres          VARCHAR(100) NOT NULL,
    apellido_paterno VARCHAR(100) NOT NULL,
    apellido_materno VARCHAR(100) NOT NULL,
    num_documento    VARCHAR(20)  NOT NULL UNIQUE,
    telefono         VARCHAR(20),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario      BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    id_persona      BIGINT       NOT NULL UNIQUE REFERENCES persona (id_persona),
    id_rol          INTEGER      NOT NULL REFERENCES rol (id_rol),
    limite_atencion INTEGER      NOT NULL DEFAULT 5
);

-- 4. AUDITORÍA BÁSICA (Esquema auditoria — SIGCON)
CREATE SCHEMA IF NOT EXISTS auditoria;

CREATE TABLE IF NOT EXISTS auditoria.evento (
    id_evento          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_esquema     VARCHAR(100)  NOT NULL,
    nombre_tabla       VARCHAR(100)  NOT NULL,
    id_registro        VARCHAR(150)  NOT NULL,
    id_usuario         BIGINT        NOT NULL,
    modulo             VARCHAR(100),
    operacion          VARCHAR(30)   NOT NULL,
    fecha_evento       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    ip_origen          INET,
    metodo_http        VARCHAR(10),
    endpoint           VARCHAR(500),
    codigo_http        INTEGER,
    resultado          VARCHAR(30)   NOT NULL,
    motivo             VARCHAR(500),
    id_interaccion     UUID,
    version_aplicacion VARCHAR(50),
    CONSTRAINT chk_resultado CHECK (resultado IN ('SUCCESS', 'FAILURE'))
);

CREATE TABLE IF NOT EXISTS auditoria.cambio (
    id_cambio      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_evento      BIGINT       NOT NULL REFERENCES auditoria.evento (id_evento),
    nombre_campo   VARCHAR(150) NOT NULL,
    valor_anterior TEXT,
    valor_nuevo    TEXT
);

CREATE INDEX IF NOT EXISTS idx_evento_tabla_registro
    ON auditoria.evento (nombre_esquema, nombre_tabla, id_registro, fecha_evento DESC);
CREATE INDEX IF NOT EXISTS idx_evento_usuario
    ON auditoria.evento (id_usuario, fecha_evento DESC);
CREATE INDEX IF NOT EXISTS idx_evento_ip
    ON auditoria.evento (ip_origen);
CREATE INDEX IF NOT EXISTS idx_evento_interaccion
    ON auditoria.evento (id_interaccion);
CREATE INDEX IF NOT EXISTS idx_cambio_evento
    ON auditoria.cambio (id_evento);
