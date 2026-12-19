-- ============================================================
-- VIAJES AJT - BASE DE DATOS v2 (Migrada a SQL Server / T-SQL)
-- Compatible con SQL Server 2016 / 2019 / 2022 (Express)
-- ============================================================

USE master;
GO

-- Eliminar base de datos si existe (solo en desarrollo)
IF DB_ID(N'viajes_ajt') IS NOT NULL
BEGIN
    ALTER DATABASE viajes_ajt SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE viajes_ajt;
END
GO

CREATE DATABASE viajes_ajt;
GO

USE viajes_ajt;
GO

-- ============================================================
-- MÓDULO 1: PERSONAS
-- ============================================================

CREATE TABLE roles (
    id_rol       TINYINT IDENTITY(1,1) PRIMARY KEY,
    nombre       NVARCHAR(30) NOT NULL UNIQUE,      -- CLIENTE, ADMINISTRADOR
    descripcion  NVARCHAR(150) NULL
);
GO

CREATE TABLE personas (
    id_persona        INT IDENTITY(1,1) PRIMARY KEY,
    nombres           NVARCHAR(100) NOT NULL,
    apellidos         NVARCHAR(100) NOT NULL,
    tipo_documento    NVARCHAR(15) NOT NULL,
    numero_documento  NVARCHAR(20) NOT NULL,
    fecha_nacimiento  DATE NULL,                    -- obligatoria para pasajeros (la app lo valida)
    telefono          NVARCHAR(20) NULL,
    created_at        DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uk_persona_documento UNIQUE (tipo_documento, numero_documento),
    CONSTRAINT ck_personas_tipo_doc CHECK (tipo_documento IN (N'DNI', N'PASAPORTE', N'CE'))
);
GO

CREATE TABLE usuarios (
    id_usuario     INT IDENTITY(1,1) PRIMARY KEY,
    id_persona     INT NOT NULL UNIQUE,             -- una persona, una cuenta
    id_rol         TINYINT NOT NULL,
    email          NVARCHAR(120) NOT NULL UNIQUE,
    password_hash  NVARCHAR(255) NOT NULL,          -- BCrypt
    activo         BIT NOT NULL DEFAULT 1,
    created_at     DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_usuarios_persona FOREIGN KEY (id_persona)
        REFERENCES personas(id_persona) ON DELETE NO ACTION,
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (id_rol)
        REFERENCES roles(id_rol) ON DELETE NO ACTION
);
GO

-- ============================================================
-- MÓDULO 2: SERVICIOS
-- ============================================================

CREATE TABLE ciudades (
    id_ciudad  INT IDENTITY(1,1) PRIMARY KEY,
    nombre     NVARCHAR(100) NOT NULL,
    pais       NVARCHAR(80) NOT NULL,
    CONSTRAINT uk_ciudad_pais UNIQUE (nombre, pais)
);
GO

CREATE TABLE transportes (
    id_transporte  INT IDENTITY(1,1) PRIMARY KEY,
    nombre         NVARCHAR(120) NOT NULL UNIQUE,   -- LATAM, Sky, Cruz del Sur...
    tipo           NVARCHAR(15) NOT NULL,
    telefono       NVARCHAR(20) NULL,
    activo         BIT NOT NULL DEFAULT 1,
    CONSTRAINT ck_transportes_tipo CHECK (tipo IN (N'AEREO', N'TERRESTRE', N'FLUVIAL'))
);
GO

CREATE TABLE hospedajes (
    id_hospedaje  INT IDENTITY(1,1) PRIMARY KEY,
    id_ciudad     INT NOT NULL,
    nombre        NVARCHAR(150) NOT NULL,
    direccion     NVARCHAR(250) NULL,
    estrellas     TINYINT NULL,
    telefono      NVARCHAR(20) NULL,
    activo        BIT NOT NULL DEFAULT 1,
    CONSTRAINT uk_hospedaje UNIQUE (id_ciudad, nombre),
    CONSTRAINT fk_hospedajes_ciudad FOREIGN KEY (id_ciudad)
        REFERENCES ciudades(id_ciudad) ON DELETE NO ACTION,
    CONSTRAINT ck_hospedajes_estrellas CHECK (estrellas IS NULL OR estrellas BETWEEN 1 AND 5)
);
GO

CREATE TABLE paquetes (
    id_paquete         INT IDENTITY(1,1) PRIMARY KEY,
    id_ciudad_destino  INT NOT NULL,
    id_usuario_creador INT NOT NULL,                -- administrador que lo armó
    nombre             NVARCHAR(150) NOT NULL,
    descripcion        NVARCHAR(MAX) NULL,
    ambito             NVARCHAR(15) NOT NULL,       -- regla de menores de 2 años
    fecha_salida       DATE NOT NULL,
    fecha_retorno      DATE NOT NULL,
    precio             DECIMAL(10,2) NOT NULL,      -- por adulto, en soles
    cupo_total         SMALLINT NOT NULL,
    cupos_disponibles  SMALLINT NOT NULL,
    imagen_url         NVARCHAR(500) NULL,
    estado             NVARCHAR(15) NOT NULL DEFAULT N'DISPONIBLE',
    created_at         DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_paquetes_ciudad FOREIGN KEY (id_ciudad_destino)
        REFERENCES ciudades(id_ciudad) ON DELETE NO ACTION,
    CONSTRAINT fk_paquetes_usuario FOREIGN KEY (id_usuario_creador)
        REFERENCES usuarios(id_usuario) ON DELETE NO ACTION,
    CONSTRAINT ck_paquetes_ambito CHECK (ambito IN (N'NACIONAL', N'INTERNACIONAL')),
    CONSTRAINT ck_paquetes_estado CHECK (estado IN (N'DISPONIBLE', N'AGOTADO', N'CERRADO', N'CANCELADO')),
    CONSTRAINT ck_paquetes_fechas CHECK (fecha_retorno >= fecha_salida),
    CONSTRAINT ck_paquetes_precio CHECK (precio >= 0),
    CONSTRAINT ck_paquetes_cupo_total CHECK (cupo_total > 0),
    CONSTRAINT ck_paquetes_cupos_disp CHECK (cupos_disponibles >= 0 AND cupos_disponibles <= cupo_total)
);
GO

CREATE INDEX idx_paquetes_busqueda ON paquetes (estado, fecha_salida);
GO

CREATE TABLE paquete_transportes (
    id_paquete_transporte  INT IDENTITY(1,1) PRIMARY KEY,
    id_paquete             INT NOT NULL,
    id_transporte          INT NOT NULL,
    id_ciudad_origen       INT NOT NULL,
    id_ciudad_destino      INT NOT NULL,
    tramo                  NVARCHAR(15) NOT NULL,
    orden                  TINYINT NOT NULL,        -- 1, 2, 3... (escalas en orden)
    codigo_servicio        NVARCHAR(20) NULL,       -- n.º de vuelo o de bus
    fecha_hora_salida      DATETIME2 NOT NULL,
    fecha_hora_llegada     DATETIME2 NOT NULL,
    CONSTRAINT uk_paquete_orden UNIQUE (id_paquete, orden),
    CONSTRAINT fk_pt_paquete FOREIGN KEY (id_paquete)
        REFERENCES paquetes(id_paquete) ON DELETE CASCADE,
    CONSTRAINT fk_pt_transporte FOREIGN KEY (id_transporte)
        REFERENCES transportes(id_transporte) ON DELETE NO ACTION,
    CONSTRAINT fk_pt_ciudad_origen FOREIGN KEY (id_ciudad_origen)
        REFERENCES ciudades(id_ciudad) ON DELETE NO ACTION,
    CONSTRAINT fk_pt_ciudad_destino FOREIGN KEY (id_ciudad_destino)
        REFERENCES ciudades(id_ciudad) ON DELETE NO ACTION,
    CONSTRAINT ck_pt_tramo CHECK (tramo IN (N'IDA', N'INTERNO', N'RETORNO')),
    CONSTRAINT ck_pt_fechas CHECK (fecha_hora_llegada > fecha_hora_salida)
);
GO

CREATE TABLE paquete_hospedajes (
    id_paquete_hospedaje  INT IDENTITY(1,1) PRIMARY KEY,
    id_paquete            INT NOT NULL,
    id_hospedaje          INT NOT NULL,
    fecha_checkin         DATE NOT NULL,
    fecha_checkout        DATE NOT NULL,
    tipo_habitacion       NVARCHAR(15) NOT NULL,
    regimen               NVARCHAR(25) NOT NULL,
    CONSTRAINT fk_ph_paquete FOREIGN KEY (id_paquete)
        REFERENCES paquetes(id_paquete) ON DELETE CASCADE,
    CONSTRAINT fk_ph_hospedaje FOREIGN KEY (id_hospedaje)
        REFERENCES hospedajes(id_hospedaje) ON DELETE NO ACTION,
    CONSTRAINT ck_ph_habitacion CHECK (tipo_habitacion IN (N'SIMPLE', N'DOBLE', N'TRIPLE', N'FAMILIAR')),
    CONSTRAINT ck_ph_regimen CHECK (regimen IN (N'SOLO_ALOJAMIENTO', N'DESAYUNO', N'MEDIA_PENSION', N'TODO_INCLUIDO')),
    CONSTRAINT ck_ph_fechas CHECK (fecha_checkout > fecha_checkin)
);
GO

-- ============================================================
-- MÓDULO 3: OPERACIONES
-- ============================================================

CREATE TABLE reservas (
    id_reserva        INT IDENTITY(1,1) PRIMARY KEY,
    id_usuario        INT NOT NULL,                 -- cliente que reserva
    codigo            NVARCHAR(12) NOT NULL UNIQUE, -- AJT-XXXXXX
    estado            NVARCHAR(15) NOT NULL DEFAULT N'PENDIENTE',
    monto_total       DECIMAL(10,2) NOT NULL,       -- suma de los subtotales del detalle
    fecha_reserva     DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    fecha_expiracion  DATETIME2 NOT NULL,           -- hasta cuándo se puede pagar
    observaciones     NVARCHAR(300) NULL,
    CONSTRAINT fk_reservas_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario) ON DELETE NO ACTION,
    CONSTRAINT ck_reservas_estado CHECK (estado IN (N'PENDIENTE', N'PAGADA', N'CANCELADA', N'EXPIRADA')),
    CONSTRAINT ck_reservas_monto CHECK (monto_total >= 0),
    CONSTRAINT ck_reservas_fechas CHECK (fecha_expiracion > fecha_reserva)
);
GO

CREATE INDEX idx_reservas_estado ON reservas (estado, fecha_expiracion);
GO

CREATE TABLE reserva_detalle (
    id_reserva_detalle  INT IDENTITY(1,1) PRIMARY KEY,
    id_reserva          INT NOT NULL,
    id_paquete          INT NOT NULL,
    precio_unitario     DECIMAL(10,2) NOT NULL,     -- precio del paquete al momento de reservar
    subtotal            DECIMAL(10,2) NOT NULL,     -- suma de precio_aplicado de sus pasajeros
    CONSTRAINT uk_reserva_paquete UNIQUE (id_reserva, id_paquete),
    CONSTRAINT fk_rd_reserva FOREIGN KEY (id_reserva)
        REFERENCES reservas(id_reserva) ON DELETE CASCADE,
    CONSTRAINT fk_rd_paquete FOREIGN KEY (id_paquete)
        REFERENCES paquetes(id_paquete) ON DELETE NO ACTION,
    CONSTRAINT ck_rd_precio CHECK (precio_unitario >= 0),
    CONSTRAINT ck_rd_subtotal CHECK (subtotal >= 0)
);
GO

CREATE TABLE reserva_pasajeros (
    id_reserva_pasajero  INT IDENTITY(1,1) PRIMARY KEY,
    id_reserva_detalle   INT NOT NULL,
    id_persona           INT NOT NULL,
    es_menor_2           BIT NOT NULL DEFAULT 0,    -- menor de 2 años a la fecha de salida
    precio_aplicado      DECIMAL(10,2) NOT NULL,    -- 100 %, 70 % o 0 % según la regla
    CONSTRAINT uk_detalle_persona UNIQUE (id_reserva_detalle, id_persona),
    CONSTRAINT fk_rp_detalle FOREIGN KEY (id_reserva_detalle)
        REFERENCES reserva_detalle(id_reserva_detalle) ON DELETE CASCADE,
    CONSTRAINT fk_rp_persona FOREIGN KEY (id_persona)
        REFERENCES personas(id_persona) ON DELETE NO ACTION,
    CONSTRAINT ck_rp_precio CHECK (precio_aplicado >= 0)
);
GO

CREATE TABLE pagos (
    id_pago                 INT IDENTITY(1,1) PRIMARY KEY,
    id_reserva              INT NOT NULL,
    metodo                  NVARCHAR(20) NOT NULL,
    monto                   DECIMAL(10,2) NOT NULL,
    numero_operacion        NVARCHAR(50) NOT NULL,
    comprobante_url         NVARCHAR(500) NOT NULL,
    estado                  NVARCHAR(15) NOT NULL DEFAULT N'PENDIENTE',
    motivo_rechazo          NVARCHAR(300) NULL,
    id_usuario_verificador  INT NULL,               -- administrador que revisó el pago
    fecha_pago              DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    fecha_verificacion      DATETIME2 NULL,
    CONSTRAINT uk_pago_operacion UNIQUE (metodo, numero_operacion),
    CONSTRAINT fk_pagos_reserva FOREIGN KEY (id_reserva)
        REFERENCES reservas(id_reserva) ON DELETE NO ACTION,
    CONSTRAINT fk_pagos_verificador FOREIGN KEY (id_usuario_verificador)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL,
    CONSTRAINT ck_pagos_metodo CHECK (metodo IN (N'YAPE', N'PLIN', N'TRANSFERENCIA')),
    CONSTRAINT ck_pagos_estado CHECK (estado IN (N'PENDIENTE', N'VALIDADO', N'RECHAZADO')),
    CONSTRAINT ck_pagos_monto CHECK (monto > 0)
);
GO

CREATE INDEX idx_pagos_estado ON pagos (estado);
GO

CREATE TABLE reclamaciones (
    id_reclamacion       INT IDENTITY(1,1) PRIMARY KEY,
    id_usuario           INT NOT NULL,              -- cliente que reclama
    id_reserva           INT NULL,                  -- reserva relacionada, si aplica
    codigo               NVARCHAR(12) NOT NULL UNIQUE, -- REC-XXXXXX
    tipo                 NVARCHAR(15) NOT NULL,
    descripcion          NVARCHAR(MAX) NOT NULL,
    pedido               NVARCHAR(MAX) NULL,        -- qué solicita el cliente
    estado               NVARCHAR(15) NOT NULL DEFAULT N'NUEVO',
    respuesta            NVARCHAR(MAX) NULL,
    id_usuario_responde  INT NULL,                  -- administrador que responde
    fecha_respuesta      DATETIME2 NULL,
    created_at           DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_rec_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario) ON DELETE NO ACTION,
    CONSTRAINT fk_rec_reserva FOREIGN KEY (id_reserva)
        REFERENCES reservas(id_reserva) ON DELETE SET NULL,
    CONSTRAINT fk_rec_responde FOREIGN KEY (id_usuario_responde)
        REFERENCES usuarios(id_usuario) ON DELETE SET NULL,
    CONSTRAINT ck_rec_tipo CHECK (tipo IN (N'RECLAMO', N'QUEJA')),
    CONSTRAINT ck_rec_estado CHECK (estado IN (N'NUEVO', N'EN_PROCESO', N'RESUELTO'))
);
GO

CREATE INDEX idx_reclamaciones_estado ON reclamaciones (estado);
GO

-- ============================================================
-- DATOS INICIALES MÍNIMOS
-- ============================================================

INSERT INTO roles (nombre, descripcion) VALUES
(N'CLIENTE', N'Reserva paquetes, paga y registra reclamaciones'),
(N'ADMINISTRADOR', N'Arma paquetes, valida pagos y responde reclamaciones');

INSERT INTO ciudades (nombre, pais) VALUES
(N'Lima', N'Peru'), (N'Cusco', N'Peru'), (N'Arequipa', N'Peru'),
(N'Iquitos', N'Peru'), (N'Cancun', N'Mexico'), (N'Buenos Aires', N'Argentina');

INSERT INTO transportes (nombre, tipo) VALUES
(N'LATAM Airlines', N'AEREO'), (N'Sky Airline', N'AEREO'), (N'Cruz del Sur', N'TERRESTRE');
GO

-- ============================================================
-- FIN DEL ESQUEMA (14 tablas)
-- ============================================================