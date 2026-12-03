-- Esquema de la base de datos de AgroAlerta (MySQL 8 / MariaDB 10.5+).
-- No es obligatorio ejecutarlo: Spring Boot crea estas tablas solo al arrancar (ddl-auto=update).
-- Sirve como referencia, o para crear la base a mano en phpMyAdmin / MySQL Workbench.

CREATE DATABASE IF NOT EXISTS agroalerta
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE agroalerta;

CREATE TABLE IF NOT EXISTS usuarios (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  email           VARCHAR(120) NOT NULL,
  password_hash   VARCHAR(100) NOT NULL,          -- BCrypt, nunca texto plano
  nombre          VARCHAR(100) NOT NULL,
  cargo           VARCHAR(100) NOT NULL,
  turno           VARCHAR(60)  NOT NULL,
  rol             VARCHAR(20)  NOT NULL,          -- TECNICO | SUPERVISOR | GERENTE
  activo          BIT(1)       NOT NULL DEFAULT b'1',
  creado_en       DATETIME(6)  NOT NULL,
  actualizado_en  DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_email (email)
);

CREATE TABLE IF NOT EXISTS sesiones (
  token_hash  VARCHAR(64) NOT NULL,               -- SHA-256 del token que guarda la app
  usuario_id  BIGINT      NOT NULL,
  creada_en   DATETIME(6) NOT NULL,
  expira_en   DATETIME(6) NOT NULL,
  PRIMARY KEY (token_hash),
  KEY idx_sesiones_usuario (usuario_id),
  CONSTRAINT fk_sesiones_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

-- ───────────── Predio: sensores, lecturas y actuadores ─────────────
-- La app ya no trae estos datos fijos: todo se lee de estas tablas a través de la API.

CREATE TABLE IF NOT EXISTS cuarteles (
  id              VARCHAR(40)  NOT NULL,
  nombre          VARCHAR(100) NOT NULL,
  cultivo         VARCHAR(60)  NOT NULL,
  sector          VARCHAR(60)  NOT NULL,
  superficie      VARCHAR(30)  NOT NULL,
  estacion        VARCHAR(20)  NOT NULL,
  caudal_nominal  INT          NOT NULL,             -- L/min
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS sensores (
  id                  VARCHAR(60)  NOT NULL,          -- ej. norte_temperatura
  cuartel_id          VARCHAR(40)  NOT NULL,
  tipo_clave          VARCHAR(20)  NOT NULL,          -- humedad | temperatura | radiacion | estanque | caudal
  nombre              VARCHAR(60)  NOT NULL,
  unidad              VARCHAR(10)  NOT NULL,
  valor               DOUBLE       NOT NULL,          -- última lectura
  estado_medicion     VARCHAR(20)  NOT NULL,          -- Operativo | Advertencia | Crítico
  lectura_en          DATETIME(6)  NOT NULL,
  estado_tecnico      VARCHAR(20)  NOT NULL,          -- OK | EN_MANTENCION | ERROR
  estado_tecnico_en   DATETIME(6)  NULL,
  estado_tecnico_por  VARCHAR(100) NULL,
  PRIMARY KEY (id),
  KEY idx_sensores_cuartel (cuartel_id),
  CONSTRAINT fk_sensores_cuartel FOREIGN KEY (cuartel_id) REFERENCES cuarteles (id)
);

CREATE TABLE IF NOT EXISTS lecturas (
  id               BIGINT      NOT NULL AUTO_INCREMENT,
  sensor_id        VARCHAR(60) NOT NULL,
  valor            DOUBLE      NOT NULL,
  estado_medicion  VARCHAR(20) NOT NULL,
  registrada_en    DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_lecturas_sensor_fecha (sensor_id, registrada_en),
  KEY idx_lecturas_fecha (registrada_en),
  CONSTRAINT fk_lecturas_sensor FOREIGN KEY (sensor_id) REFERENCES sensores (id)
);

CREATE TABLE IF NOT EXISTS actuadores (
  id               VARCHAR(60)  NOT NULL,
  cuartel_id       VARCHAR(40)  NOT NULL,
  tipo             VARCHAR(20)  NOT NULL,             -- valvula | bomba | antihelada
  nombre           VARCHAR(100) NOT NULL,
  detalle          VARCHAR(150) NOT NULL,
  estado           VARCHAR(20)  NOT NULL,             -- Activa | Apagada | Encendida | En espera
  tono             VARCHAR(10)  NOT NULL,             -- Verde | Aviso | Azul | Rojo
  actualizado_en   DATETIME(6)  NOT NULL,
  actualizado_por  VARCHAR(100) NULL,
  PRIMARY KEY (id),
  KEY idx_actuadores_cuartel (cuartel_id),
  CONSTRAINT fk_actuadores_cuartel FOREIGN KEY (cuartel_id) REFERENCES cuarteles (id)
);

CREATE TABLE IF NOT EXISTS eventos_tecnicos (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  sensor_id        VARCHAR(60)  NOT NULL,
  estado_anterior  VARCHAR(20)  NOT NULL,
  estado_nuevo     VARCHAR(20)  NOT NULL,
  observacion      VARCHAR(500) NOT NULL,
  tecnico          VARCHAR(100) NOT NULL,
  creado_en        DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY idx_eventos_tecnicos_fecha (creado_en),
  CONSTRAINT fk_eventos_tecnicos_sensor FOREIGN KEY (sensor_id) REFERENCES sensores (id)
);

CREATE TABLE IF NOT EXISTS eventos_actuadores (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  actuador_id      VARCHAR(60)  NOT NULL,
  estado_anterior  VARCHAR(20)  NOT NULL,
  estado_nuevo     VARCHAR(20)  NOT NULL,
  usuario          VARCHAR(100) NOT NULL,
  creado_en        DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY idx_eventos_actuadores_actuador (actuador_id, creado_en),
  CONSTRAINT fk_eventos_actuadores_actuador FOREIGN KEY (actuador_id) REFERENCES actuadores (id)
);
