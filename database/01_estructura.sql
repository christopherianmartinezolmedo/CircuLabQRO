-- =====================================================================
--  CircuLab QRO - Plataforma de acopio y reciclaje para Querétaro
--  Script 01: estructura de la base de datos (MySQL 8.0 o superior)
--  Materia: Administración de bases de datos - UPQ, IDIA 222
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS circulab_qro;
CREATE DATABASE circulab_qro
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE circulab_qro;

-- ---------------------------------------------------------------------
-- 1. Ubicación geográfica
-- ---------------------------------------------------------------------
CREATE TABLE municipio (
    municipio_id   INT          NOT NULL AUTO_INCREMENT,
    clave_inegi    CHAR(3)      NOT NULL,
    nombre         VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_municipio PRIMARY KEY (municipio_id),
    CONSTRAINT uq_municipio_clave UNIQUE (clave_inegi),
    CONSTRAINT uq_municipio_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE colonia (
    colonia_id     INT          NOT NULL AUTO_INCREMENT,
    municipio_id   INT          NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    codigo_postal  CHAR(5)      NOT NULL,
    CONSTRAINT pk_colonia PRIMARY KEY (colonia_id),
    CONSTRAINT uq_colonia UNIQUE (municipio_id, nombre, codigo_postal),
    CONSTRAINT fk_colonia_municipio FOREIGN KEY (municipio_id)
        REFERENCES municipio (municipio_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_colonia_cp CHECK (codigo_postal REGEXP '^[0-9]{5}$')
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 2. Participantes (supertipo) y sus subtipos (especialización EER)
-- ---------------------------------------------------------------------
CREATE TABLE participante (
    participante_id    INT          NOT NULL AUTO_INCREMENT,
    tipo_participante  ENUM('CIUDADANO','ESCUELA','EMPRESA') NOT NULL,
    correo             VARCHAR(120) NOT NULL,
    telefono           VARCHAR(15)  NULL,
    colonia_id         INT          NOT NULL,
    calle_numero       VARCHAR(120) NULL,
    puntos_acumulados  INT          NOT NULL DEFAULT 0,
    fecha_registro     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo             BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_participante PRIMARY KEY (participante_id),
    CONSTRAINT uq_participante_correo UNIQUE (correo),
    CONSTRAINT fk_participante_colonia FOREIGN KEY (colonia_id)
        REFERENCES colonia (colonia_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_participante_puntos CHECK (puntos_acumulados >= 0)
) ENGINE = InnoDB;

CREATE TABLE ciudadano (
    participante_id   INT         NOT NULL,
    nombre            VARCHAR(60) NOT NULL,
    apellido_paterno  VARCHAR(60) NOT NULL,
    apellido_materno  VARCHAR(60) NULL,
    fecha_nacimiento  DATE        NULL,
    CONSTRAINT pk_ciudadano PRIMARY KEY (participante_id),
    CONSTRAINT fk_ciudadano_participante FOREIGN KEY (participante_id)
        REFERENCES participante (participante_id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE escuela (
    participante_id  INT          NOT NULL,
    nombre           VARCHAR(150) NOT NULL,
    clave_cct        VARCHAR(10)  NOT NULL,
    nivel_educativo  ENUM('PREESCOLAR','PRIMARIA','SECUNDARIA','MEDIA SUPERIOR','SUPERIOR') NOT NULL,
    numero_alumnos   INT          NULL,
    CONSTRAINT pk_escuela PRIMARY KEY (participante_id),
    CONSTRAINT uq_escuela_cct UNIQUE (clave_cct),
    CONSTRAINT fk_escuela_participante FOREIGN KEY (participante_id)
        REFERENCES participante (participante_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_escuela_alumnos CHECK (numero_alumnos IS NULL OR numero_alumnos > 0)
) ENGINE = InnoDB;

CREATE TABLE empresa (
    participante_id  INT          NOT NULL,
    razon_social     VARCHAR(150) NOT NULL,
    rfc              VARCHAR(13)  NOT NULL,
    giro             VARCHAR(100) NOT NULL,
    numero_empleados INT          NULL,
    CONSTRAINT pk_empresa PRIMARY KEY (participante_id),
    CONSTRAINT uq_empresa_rfc UNIQUE (rfc),
    CONSTRAINT fk_empresa_participante FOREIGN KEY (participante_id)
        REFERENCES participante (participante_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_empresa_empleados CHECK (numero_empleados IS NULL OR numero_empleados > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 3. Materiales reciclables
-- ---------------------------------------------------------------------
CREATE TABLE categoria_material (
    categoria_id  INT          NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(50)  NOT NULL,
    descripcion   VARCHAR(255) NULL,
    CONSTRAINT pk_categoria_material PRIMARY KEY (categoria_id),
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE tipo_material (
    material_id    INT           NOT NULL AUTO_INCREMENT,
    categoria_id   INT           NOT NULL,
    nombre         VARCHAR(80)   NOT NULL,
    puntos_por_kg  DECIMAL(6,2)  NOT NULL,
    CONSTRAINT pk_tipo_material PRIMARY KEY (material_id),
    CONSTRAINT uq_tipo_material_nombre UNIQUE (nombre),
    CONSTRAINT fk_tipo_material_categoria FOREIGN KEY (categoria_id)
        REFERENCES categoria_material (categoria_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_tipo_material_puntos CHECK (puntos_por_kg >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 4. Puntos de acopio
-- ---------------------------------------------------------------------
CREATE TABLE punto_acopio (
    punto_id      INT           NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(120)  NOT NULL,
    tipo_punto    ENUM('FIJO','MOVIL') NOT NULL,
    colonia_id    INT           NOT NULL,
    direccion     VARCHAR(150)  NOT NULL,
    latitud       DECIMAL(9,6)  NULL,
    longitud      DECIMAL(9,6)  NULL,
    capacidad_kg  DECIMAL(10,2) NOT NULL,
    responsable   VARCHAR(100)  NULL,
    activo        BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_punto_acopio PRIMARY KEY (punto_id),
    CONSTRAINT uq_punto_nombre UNIQUE (nombre),
    CONSTRAINT fk_punto_colonia FOREIGN KEY (colonia_id)
        REFERENCES colonia (colonia_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_punto_capacidad CHECK (capacidad_kg > 0),
    CONSTRAINT ck_punto_latitud CHECK (latitud IS NULL OR latitud BETWEEN -90 AND 90),
    CONSTRAINT ck_punto_longitud CHECK (longitud IS NULL OR longitud BETWEEN -180 AND 180)
) ENGINE = InnoDB;

CREATE TABLE horario_punto (
    horario_id     INT      NOT NULL AUTO_INCREMENT,
    punto_id       INT      NOT NULL,
    dia_semana     TINYINT  NOT NULL COMMENT '1 = lunes ... 7 = domingo',
    hora_apertura  TIME     NOT NULL,
    hora_cierre    TIME     NOT NULL,
    CONSTRAINT pk_horario_punto PRIMARY KEY (horario_id),
    CONSTRAINT uq_horario_punto_dia UNIQUE (punto_id, dia_semana),
    CONSTRAINT fk_horario_punto FOREIGN KEY (punto_id)
        REFERENCES punto_acopio (punto_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_horario_dia CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_horario_rango CHECK (hora_cierre > hora_apertura)
) ENGINE = InnoDB;

-- Relación M:N: materiales que acepta cada punto de acopio
CREATE TABLE punto_material (
    punto_id     INT NOT NULL,
    material_id  INT NOT NULL,
    CONSTRAINT pk_punto_material PRIMARY KEY (punto_id, material_id),
    CONSTRAINT fk_pm_punto FOREIGN KEY (punto_id)
        REFERENCES punto_acopio (punto_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_pm_material FOREIGN KEY (material_id)
        REFERENCES tipo_material (material_id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 5. Recicladores (fuente: DENUE, INEGI) y su flota
-- ---------------------------------------------------------------------
CREATE TABLE reciclador (
    reciclador_id  INT          NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(150) NOT NULL,
    municipio_id   INT          NOT NULL,
    fuente         VARCHAR(60)  NOT NULL DEFAULT 'DENUE (INEGI)',
    telefono       VARCHAR(15)  NULL,
    correo         VARCHAR(120) NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_reciclador PRIMARY KEY (reciclador_id),
    CONSTRAINT uq_reciclador UNIQUE (nombre, municipio_id),
    CONSTRAINT fk_reciclador_municipio FOREIGN KEY (municipio_id)
        REFERENCES municipio (municipio_id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Relación M:N: materiales que compra cada reciclador y su precio
CREATE TABLE reciclador_material (
    reciclador_id  INT           NOT NULL,
    material_id    INT           NOT NULL,
    precio_kg      DECIMAL(8,2)  NOT NULL,
    CONSTRAINT pk_reciclador_material PRIMARY KEY (reciclador_id, material_id),
    CONSTRAINT fk_rm_reciclador FOREIGN KEY (reciclador_id)
        REFERENCES reciclador (reciclador_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_rm_material FOREIGN KEY (material_id)
        REFERENCES tipo_material (material_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_rm_precio CHECK (precio_kg >= 0)
) ENGINE = InnoDB;

CREATE TABLE vehiculo (
    vehiculo_id    INT           NOT NULL AUTO_INCREMENT,
    reciclador_id  INT           NOT NULL,
    placas         VARCHAR(10)   NOT NULL,
    tipo_vehiculo  ENUM('CAMIONETA','CAMION','TORTON','REMOLQUE') NOT NULL,
    capacidad_kg   DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (vehiculo_id),
    CONSTRAINT uq_vehiculo_placas UNIQUE (placas),
    CONSTRAINT fk_vehiculo_reciclador FOREIGN KEY (reciclador_id)
        REFERENCES reciclador (reciclador_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_vehiculo_capacidad CHECK (capacidad_kg > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 6. Operación: entregas, lotes y recolecciones
-- ---------------------------------------------------------------------
CREATE TABLE entrega (
    entrega_id        INT          NOT NULL AUTO_INCREMENT,
    participante_id   INT          NOT NULL,
    punto_id          INT          NOT NULL,
    fecha_entrega     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    puntos_otorgados  INT          NOT NULL DEFAULT 0,
    observaciones     VARCHAR(255) NULL,
    CONSTRAINT pk_entrega PRIMARY KEY (entrega_id),
    CONSTRAINT fk_entrega_participante FOREIGN KEY (participante_id)
        REFERENCES participante (participante_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_entrega_punto FOREIGN KEY (punto_id)
        REFERENCES punto_acopio (punto_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_entrega_puntos CHECK (puntos_otorgados >= 0)
) ENGINE = InnoDB;

CREATE TABLE detalle_entrega (
    entrega_id   INT           NOT NULL,
    material_id  INT           NOT NULL,
    peso_kg      DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_detalle_entrega PRIMARY KEY (entrega_id, material_id),
    CONSTRAINT fk_detalle_entrega FOREIGN KEY (entrega_id)
        REFERENCES entrega (entrega_id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_material FOREIGN KEY (material_id)
        REFERENCES tipo_material (material_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_detalle_peso CHECK (peso_kg > 0)
) ENGINE = InnoDB;

CREATE TABLE lote (
    lote_id         INT           NOT NULL AUTO_INCREMENT,
    punto_id        INT           NOT NULL,
    material_id     INT           NOT NULL,
    fecha_apertura  DATE          NOT NULL,
    fecha_cierre    DATE          NULL,
    peso_total_kg   DECIMAL(10,2) NOT NULL DEFAULT 0,
    estado          ENUM('ABIERTO','CERRADO','RECOLECTADO') NOT NULL DEFAULT 'ABIERTO',
    CONSTRAINT pk_lote PRIMARY KEY (lote_id),
    CONSTRAINT fk_lote_punto FOREIGN KEY (punto_id)
        REFERENCES punto_acopio (punto_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_lote_material FOREIGN KEY (material_id)
        REFERENCES tipo_material (material_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_lote_peso CHECK (peso_total_kg >= 0),
    CONSTRAINT ck_lote_fechas CHECK (fecha_cierre IS NULL OR fecha_cierre >= fecha_apertura)
) ENGINE = InnoDB;

CREATE TABLE recoleccion (
    recoleccion_id     INT           NOT NULL AUTO_INCREMENT,
    lote_id            INT           NOT NULL,
    reciclador_id      INT           NOT NULL,
    vehiculo_id        INT           NULL,
    fecha_programada   DATE          NOT NULL,
    fecha_realizada    DATE          NULL,
    peso_recibido_kg   DECIMAL(10,2) NULL,
    estado             ENUM('PROGRAMADA','REALIZADA','CANCELADA') NOT NULL DEFAULT 'PROGRAMADA',
    CONSTRAINT pk_recoleccion PRIMARY KEY (recoleccion_id),
    CONSTRAINT uq_recoleccion_lote UNIQUE (lote_id),
    CONSTRAINT fk_recoleccion_lote FOREIGN KEY (lote_id)
        REFERENCES lote (lote_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_recoleccion_reciclador FOREIGN KEY (reciclador_id)
        REFERENCES reciclador (reciclador_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_recoleccion_vehiculo FOREIGN KEY (vehiculo_id)
        REFERENCES vehiculo (vehiculo_id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_recoleccion_peso CHECK (peso_recibido_kg IS NULL OR peso_recibido_kg >= 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 7. Incentivos: recompensas y canjes
-- ---------------------------------------------------------------------
CREATE TABLE recompensa (
    recompensa_id  INT          NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    descripcion    VARCHAR(255) NULL,
    costo_puntos   INT          NOT NULL,
    stock          INT          NOT NULL DEFAULT 0,
    activa         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_recompensa PRIMARY KEY (recompensa_id),
    CONSTRAINT uq_recompensa_nombre UNIQUE (nombre),
    CONSTRAINT ck_recompensa_costo CHECK (costo_puntos > 0),
    CONSTRAINT ck_recompensa_stock CHECK (stock >= 0)
) ENGINE = InnoDB;

CREATE TABLE canje (
    canje_id         INT      NOT NULL AUTO_INCREMENT,
    participante_id  INT      NOT NULL,
    recompensa_id    INT      NOT NULL,
    fecha_canje      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    puntos_usados    INT      NOT NULL,
    CONSTRAINT pk_canje PRIMARY KEY (canje_id),
    CONSTRAINT fk_canje_participante FOREIGN KEY (participante_id)
        REFERENCES participante (participante_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_canje_recompensa FOREIGN KEY (recompensa_id)
        REFERENCES recompensa (recompensa_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_canje_puntos CHECK (puntos_usados > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 8. Índices de apoyo para las consultas frecuentes
-- ---------------------------------------------------------------------
CREATE INDEX ix_entrega_fecha ON entrega (fecha_entrega);
CREATE INDEX ix_participante_tipo ON participante (tipo_participante);
CREATE INDEX ix_lote_estado ON lote (estado);

-- ---------------------------------------------------------------------
-- 9. Vistas para estadísticas
-- ---------------------------------------------------------------------
CREATE VIEW v_kg_por_material AS
SELECT cm.nombre AS categoria,
       tm.nombre AS material,
       ROUND(SUM(de.peso_kg), 2) AS total_kg
FROM detalle_entrega de
JOIN tipo_material tm      ON tm.material_id  = de.material_id
JOIN categoria_material cm ON cm.categoria_id = tm.categoria_id
GROUP BY cm.nombre, tm.nombre;

CREATE VIEW v_kg_por_municipio AS
SELECT m.nombre AS municipio,
       COUNT(DISTINCT e.entrega_id) AS entregas,
       ROUND(SUM(de.peso_kg), 2)    AS total_kg
FROM entrega e
JOIN detalle_entrega de ON de.entrega_id  = e.entrega_id
JOIN punto_acopio pa    ON pa.punto_id    = e.punto_id
JOIN colonia c          ON c.colonia_id   = pa.colonia_id
JOIN municipio m        ON m.municipio_id = c.municipio_id
GROUP BY m.nombre;

CREATE VIEW v_participante_nombre AS
SELECT p.participante_id,
       p.tipo_participante,
       COALESCE(CONCAT(ci.nombre, ' ', ci.apellido_paterno), es.nombre, em.razon_social) AS nombre,
       p.puntos_acumulados
FROM participante p
LEFT JOIN ciudadano ci ON ci.participante_id = p.participante_id
LEFT JOIN escuela  es  ON es.participante_id = p.participante_id
LEFT JOIN empresa  em  ON em.participante_id = p.participante_id;
