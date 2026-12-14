DROP DATABASE IF EXISTS autolimpio_db;
CREATE DATABASE autolimpio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE autolimpio_db;

-- Tabla: cliente
CREATE TABLE cliente (
                         rut VARCHAR(12) NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono VARCHAR(9) NOT NULL,

    -- Constraints de cliente
                         CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- Tabla: servicio_lavado
CREATE TABLE servicio_lavado (
                                 codigo_orden VARCHAR(10) NOT NULL,
                                 rut_cliente VARCHAR(12) NOT NULL,
                                 tipo_servicio VARCHAR(15) NOT NULL,
                                 patente VARCHAR(10) NOT NULL,
                                 fecha_ingreso DATE NOT NULL,
                                 tipo_lavado VARCHAR(15) NOT NULL,
                                 estado VARCHAR(20) NOT NULL DEFAULT 'En espera',
                                 cera_aplicada BOOLEAN NOT NULL DEFAULT FALSE,
                                 costo_total INT NOT NULL,
                                 tamano_auto VARCHAR(15) NULL,
                                 incluye_aspirado BOOLEAN NULL,
                                 tipo_carroceria VARCHAR(15) NULL,
                                 limpieza_pickup BOOLEAN NULL,

    -- Constraints de servicio_lavado
                                 CONSTRAINT pk_servicio PRIMARY KEY (codigo_orden),
                                 CONSTRAINT fk_servicio_cliente FOREIGN KEY (rut_cliente)
                                     REFERENCES cliente(rut)
                                     ON UPDATE CASCADE
                                     ON DELETE RESTRICT,
                                 CONSTRAINT chk_tipo_servicio CHECK (tipo_servicio IN ('AUTOMOVIL', 'CAMIONETA')),
                                 CONSTRAINT chk_tipo_lavado CHECK (tipo_lavado IN ('Básico', 'Full')),
                                 CONSTRAINT chk_estado CHECK (estado IN ('En espera', 'Lavando', 'Secando', 'Entregado')),
                                 CONSTRAINT chk_tamano_auto CHECK (tamano_auto IN ('Compacto', 'Sedán') OR tamano_auto IS NULL),
                                 CONSTRAINT chk_tipo_carroceria CHECK (tipo_carroceria IN ('SUV', 'Pick-Up') OR tipo_carroceria IS NULL)
);
