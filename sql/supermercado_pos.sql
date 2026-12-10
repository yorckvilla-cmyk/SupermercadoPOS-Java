-- ============================================================================
-- Sistema de Punto de Venta y Facturación para Supermercado (SupermercadoPOS)
-- Script SQL UTF-8 — MySQL / MariaDB (XAMPP)
-- 9 tablas normalizadas en singular + datos de prueba realistas (Bolivia, Bs)
-- ============================================================================

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

DROP DATABASE IF EXISTS supermercado_pos;
CREATE DATABASE supermercado_pos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE supermercado_pos;

-- ----------------------------------------------------------------------------
-- 1. Tabla producto
-- ----------------------------------------------------------------------------
CREATE TABLE producto (
    id_producto     INT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(50)    NOT NULL UNIQUE,
    nombre          VARCHAR(150)   NOT NULL,
    precio_unitario DECIMAL(10,2)  NOT NULL CHECK (precio_unitario > 0),
    stock           INT            NOT NULL DEFAULT 0 CHECK (stock >= 0),
    activo          TINYINT(1)     NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Tabla cliente
-- ----------------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente   INT AUTO_INCREMENT PRIMARY KEY,
    ci           VARCHAR(25)  NOT NULL UNIQUE,
    nombre       VARCHAR(120) NOT NULL,
    nit          VARCHAR(30)  NOT NULL,
    razon_social VARCHAR(150) NOT NULL,
    activo       TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Tabla cajero
-- ----------------------------------------------------------------------------
CREATE TABLE cajero (
    id_cajero       INT AUTO_INCREMENT PRIMARY KEY,
    ci              VARCHAR(25)  NOT NULL UNIQUE,
    nombre          VARCHAR(120) NOT NULL,
    codigo_empleado VARCHAR(30)  NOT NULL UNIQUE,
    turno           VARCHAR(40)  NOT NULL,
    activo          TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Tabla caja
-- ----------------------------------------------------------------------------
CREATE TABLE caja (
    id_caja        INT AUTO_INCREMENT PRIMARY KEY,
    numero_caja    INT           NOT NULL UNIQUE,
    monto_inicial  DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (monto_inicial >= 0),
    estado_abierta TINYINT(1)    NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Tabla apertura_caja
-- ----------------------------------------------------------------------------
CREATE TABLE apertura_caja (
    id_apertura    INT AUTO_INCREMENT PRIMARY KEY,
    id_caja        INT           NOT NULL,
    id_cajero      INT           NOT NULL,
    fecha_apertura DATETIME      NOT NULL,
    monto_inicial  DECIMAL(10,2) NOT NULL CHECK (monto_inicial >= 0),
    CONSTRAINT fk_apertura_caja   FOREIGN KEY (id_caja)   REFERENCES caja(id_caja),
    CONSTRAINT fk_apertura_cajero FOREIGN KEY (id_cajero) REFERENCES cajero(id_cajero)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Tabla venta
-- ----------------------------------------------------------------------------
CREATE TABLE venta (
    id_venta            INT AUTO_INCREMENT PRIMARY KEY,
    id_apertura         INT           NOT NULL,
    id_cliente          INT           NULL,
    id_cajero           INT           NOT NULL,
    fecha_hora          DATETIME      NOT NULL,
    subtotal            DECIMAL(10,2) NOT NULL CHECK (subtotal >= 0),
    tipo_descuento      VARCHAR(20)   NOT NULL DEFAULT 'NINGUNO',
    valor_descuento     DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (valor_descuento >= 0),
    total_descuento     DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total_descuento >= 0),
    total_final         DECIMAL(10,2) NOT NULL CHECK (total_final >= 0),
    metodo_pago         VARCHAR(20)   NOT NULL CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'QR')),
    monto_recibido      DECIMAL(10,2) NULL,
    cambio              DECIMAL(10,2) NULL,
    ultimos4_digitos    VARCHAR(4)    NULL,
    tipo_tarjeta        VARCHAR(30)   NULL,
    numero_autorizacion VARCHAR(50)   NULL,
    codigo_transaccion  VARCHAR(60)   NULL,
    banco_origen        VARCHAR(80)   NULL,
    CONSTRAINT fk_venta_apertura FOREIGN KEY (id_apertura) REFERENCES apertura_caja(id_apertura),
    CONSTRAINT fk_venta_cliente  FOREIGN KEY (id_cliente)  REFERENCES cliente(id_cliente),
    CONSTRAINT fk_venta_cajero   FOREIGN KEY (id_cajero)   REFERENCES cajero(id_cajero)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Tabla detalle_venta (congela snapshot histórico del producto y precio)
-- ----------------------------------------------------------------------------
CREATE TABLE detalle_venta (
    id_detalle      INT AUTO_INCREMENT PRIMARY KEY,
    id_venta        INT           NOT NULL,
    id_producto     INT           NOT NULL,
    codigo_producto VARCHAR(50)   NOT NULL,
    nombre_producto VARCHAR(150)  NOT NULL,
    cantidad        INT           NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario > 0),
    subtotal_linea  DECIMAL(10,2) NOT NULL CHECK (subtotal_linea >= 0),
    CONSTRAINT fk_detalle_venta    FOREIGN KEY (id_venta)    REFERENCES venta(id_venta) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Tabla comprobante
-- ----------------------------------------------------------------------------
CREATE TABLE comprobante (
    id_comprobante      INT AUTO_INCREMENT PRIMARY KEY,
    id_venta            INT           NOT NULL UNIQUE,
    tipo                VARCHAR(15)   NOT NULL CHECK (tipo IN ('FACTURA', 'TICKET')),
    numero              VARCHAR(20)   NOT NULL UNIQUE,
    fecha_emision       DATETIME      NOT NULL,
    monto_total         DECIMAL(10,2) NOT NULL CHECK (monto_total >= 0),
    nit_cliente         VARCHAR(30)   NULL,
    razon_social        VARCHAR(150)  NULL,
    codigo_control      VARCHAR(50)   NULL,
    codigo_autorizacion VARCHAR(50)   NULL,
    leyenda_pie         VARCHAR(255)  NULL,
    CONSTRAINT fk_comprobante_venta FOREIGN KEY (id_venta) REFERENCES venta(id_venta) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. Tabla cierre_caja
-- ----------------------------------------------------------------------------
CREATE TABLE cierre_caja (
    id_cierre         INT AUTO_INCREMENT PRIMARY KEY,
    id_apertura       INT           NOT NULL UNIQUE,
    fecha_cierre      DATETIME      NOT NULL,
    monto_inicial     DECIMAL(10,2) NOT NULL CHECK (monto_inicial >= 0),
    total_efectivo    DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total_efectivo >= 0),
    total_tarjeta     DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total_tarjeta >= 0),
    total_qr          DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total_qr >= 0),
    total_general     DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (total_general >= 0),
    efectivo_esperado DECIMAL(10,2) NOT NULL DEFAULT 0.00 CHECK (efectivo_esperado >= 0),
    cantidad_ventas   INT           NOT NULL DEFAULT 0 CHECK (cantidad_ventas >= 0),
    CONSTRAINT fk_cierre_apertura FOREIGN KEY (id_apertura) REFERENCES apertura_caja(id_apertura)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DATOS INICIALES DE PRUEBA (SUPERMERCADO BOLIVIANO)
-- ============================================================================

-- 25 productos de supermercado boliviano
INSERT INTO producto (codigo, nombre, precio_unitario, stock, activo) VALUES
('7771000000019', 'Arroz Grano de Oro 1 kg',               9.50,  80, 1),
('7771000000026', 'Aceite Fino Girasol 900 ml',           15.00,  60, 1),
('7771000000033', 'Azúcar Guabirá Blanca 1 kg',            7.50,  90, 1),
('7771000000040', 'Leche PIL Entera UHT 1 L',              7.00, 100, 1),
('7771000000057', 'Fideo Famosa Tallarín 400 g',           6.50,  75, 1),
('7771000000064', 'Harina Blanca Flor 1 kg',               8.50,  65, 1),
('7771000000071', 'Café Copacabana Instantáneo 170 g',    28.00,  40, 1),
('7771000000088', 'Té Windsor Canela y Clavo 20 u',        8.00,  55, 1),
('7771000000095', 'Sal Yodada Lobos 1 kg',                 3.50, 120, 1),
('7771000000101', 'Avena Princesa Instantánea 500 g',     11.00,  50, 1),
('7771000000118', 'Yogurt PIL Frutilla 1 L',              14.50,  45, 1),
('7771000000125', 'Mantequilla PIL con Sal 200 g',        16.00,  35, 1),
('7771000000132', 'Queso Criollo Chaqueño 500 g',         24.00,  30, 1),
('7771000000149', 'Huevos Frescos Maple x30',             34.00,  25, 1),
('7771000000156', 'Pan Molde Integral San Gabriel',       13.00,  40, 1),
('7771000000163', 'Pollo Sofía Entero 1 kg',              19.50,  45, 1),
('7771000000170', 'Salchicha Stege Viena 250 g',          14.00,  50, 1),
('7771000000187', 'Atún Van Camps en Aceite 160 g',       12.50,  70, 1),
('7771000000194', 'Galletas Mabel Cracker 210 g',          6.00,  85, 1),
('7771000000200', 'Gaseosa Coca-Cola 2 L',                13.50,  95, 1),
('7771000000217', 'Agua Vital sin Gas 2 L',                6.50, 110, 1),
('7771000000224', 'Jugo Del Valle Durazno 1 L',           10.50,  60, 1),
('7771000000231', 'Detergente OMO Matic 800 g',           22.00,  40, 1),
('7771000000248', 'Papel Higiénico Nacional x4',          11.50,  70, 1),
('7771000000255', 'Jabón Bolívar Azul 200 g',              5.50,  80, 1);

-- 6 clientes
INSERT INTO cliente (ci, nombre, nit, razon_social, activo) VALUES
('4812345', 'Carlos Mamani Quispe',   '4812345012', 'MAMANI QUISPE CARLOS',    1),
('5923456', 'Lucía Vargas Morales',   '5923456018', 'VARGAS MORALES LUCIA',    1),
('3745612', 'Roberto Rojas Mendoza',  '1028475021', 'IMPORTADORA ROJAS S.R.L.',1),
('6451289', 'María Elena Flores',     '6451289014', 'FLORES MARIA ELENA',      1),
('7128943', 'Jorge Luis Torrez',      '3145890019', 'DISTRIBUIDORA TORREZ',    1),
('8291045', 'Sofía Paredes Aguilar',  '8291045011', 'PAREDES AGUILAR SOFIA',   1);

-- 3 cajeros
INSERT INTO cajero (ci, nombre, codigo_empleado, turno, activo) VALUES
('6123451', 'Ana Choque',      'CAJ-001', 'Mañana', 1),
('7234562', 'Valeria Ríos',    'CAJ-002', 'Tarde',  1),
('8345673', 'Diego Fernández', 'CAJ-003', 'Noche',  1);

-- Caja Nº 1 inicialmente cerrada
INSERT INTO caja (numero_caja, monto_inicial, estado_abierta) VALUES
(1, 0.00, 0);

-- 2 aperturas históricas cerradas (2 días atrás y 1 día atrás)
INSERT INTO apertura_caja (id_caja, id_cajero, fecha_apertura, monto_inicial) VALUES
(1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 6 HOUR, 500.00),
(1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 6 HOUR, 600.00);

-- 8 ventas históricas (4 en apertura 1, 4 en apertura 2)
INSERT INTO venta (
    id_apertura, id_cliente, id_cajero, fecha_hora,
    subtotal, tipo_descuento, valor_descuento, total_descuento, total_final,
    metodo_pago, monto_recibido, cambio,
    ultimos4_digitos, tipo_tarjeta, numero_autorizacion,
    codigo_transaccion, banco_origen
) VALUES
-- Apertura 1 (hace 2 días)
(1, NULL, 1, DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR,
  48.00, 'NINGUNO',     0.00,  0.00,  48.00, 'EFECTIVO',  50.00, 2.00, NULL,   NULL,         NULL,         NULL,            NULL),
(1, 1,    1, DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 4 HOUR,
 110.00, 'PORCENTAJE', 10.00, 11.00,  99.00, 'TARJETA',   NULL,  NULL, '4821', 'VISA',       'AUT-904512', NULL,            NULL),
(1, NULL, 2, DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 3 HOUR,
  53.50, 'NINGUNO',     0.00,  0.00,  53.50, 'QR',        NULL,  NULL, NULL,   NULL,         NULL,         'QR-2026-88412', 'Banco Unión'),
(1, 3,    2, DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 2 HOUR,
 106.00, 'MONTO',      10.00, 10.00,  96.00, 'EFECTIVO', 100.00, 4.00, NULL,   NULL,         NULL,         NULL,            NULL),

-- Apertura 2 (hace 1 día)
(2, NULL, 2, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 5 HOUR,
  42.50, 'NINGUNO',     0.00,  0.00,  42.50, 'EFECTIVO',  50.00, 7.50, NULL,   NULL,         NULL,         NULL,            NULL),
(2, 2,    3, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 4 HOUR,
  80.00, 'PORCENTAJE',  5.00,  4.00,  76.00, 'QR',        NULL,  NULL, NULL,   NULL,         NULL,         'QR-2026-99104', 'BNB'),
(2, NULL, 3, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR,
  66.00, 'NINGUNO',     0.00,  0.00,  66.00, 'EFECTIVO',  70.00, 4.00, NULL,   NULL,         NULL,         NULL,            NULL),
(2, 5,    1, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 2 HOUR,
 152.00, 'MONTO',      15.00, 15.00, 137.00, 'TARJETA',   NULL,  NULL, '7390', 'MASTERCARD', 'AUT-918273', NULL,            NULL);

-- Detalles de las 8 ventas históricas (snapshots congelados)
INSERT INTO detalle_venta (id_venta, id_producto, codigo_producto, nombre_producto, cantidad, precio_unitario, subtotal_linea) VALUES
-- Venta 1 (48.00)
(1,  1, '7771000000019', 'Arroz Grano de Oro 1 kg',            2,  9.50, 19.00),
(1,  2, '7771000000026', 'Aceite Fino Girasol 900 ml',         1, 15.00, 15.00),
(1,  4, '7771000000040', 'Leche PIL Entera UHT 1 L',           2,  7.00, 14.00),
-- Venta 2 (110.00)
(2,  7, '7771000000071', 'Café Copacabana Instantáneo 170 g',  1, 28.00, 28.00),
(2, 13, '7771000000132', 'Queso Criollo Chaqueño 500 g',       2, 24.00, 48.00),
(2, 14, '7771000000149', 'Huevos Frescos Maple x30',           1, 34.00, 34.00),
-- Venta 3 (53.50)
(3, 20, '7771000000200', 'Gaseosa Coca-Cola 2 L',              2, 13.50, 27.00),
(3, 19, '7771000000194', 'Galletas Mabel Cracker 210 g',       2,  6.00, 12.00),
(3, 11, '7771000000118', 'Yogurt PIL Frutilla 1 L',            1, 14.50, 14.50),
-- Venta 4 (106.00)
(4, 23, '7771000000231', 'Detergente OMO Matic 800 g',         2, 22.00, 44.00),
(4, 24, '7771000000248', 'Papel Higiénico Nacional x4',        2, 11.50, 23.00),
(4, 16, '7771000000163', 'Pollo Sofía Entero 1 kg',            2, 19.50, 39.00),
-- Venta 5 (42.50)
(5,  3, '7771000000033', 'Azúcar Guabirá Blanca 1 kg',         3,  7.50, 22.50),
(5,  5, '7771000000057', 'Fideo Famosa Tallarín 400 g',        2,  6.50, 13.00),
(5,  9, '7771000000095', 'Sal Yodada Lobos 1 kg',              2,  3.50,  7.00),
-- Venta 6 (80.00)
(6, 12, '7771000000125', 'Mantequilla PIL con Sal 200 g',      2, 16.00, 32.00),
(6, 15, '7771000000156', 'Pan Molde Integral San Gabriel',     2, 13.00, 26.00),
(6, 10, '7771000000101', 'Avena Princesa Instantánea 500 g',   2, 11.00, 22.00),
-- Venta 7 (66.00)
(7, 17, '7771000000170', 'Salchicha Stege Viena 250 g',        2, 14.00, 28.00),
(7, 18, '7771000000187', 'Atún Van Camps en Aceite 160 g',     2, 12.50, 25.00),
(7, 21, '7771000000217', 'Agua Vital sin Gas 2 L',             2,  6.50, 13.00),
-- Venta 8 (152.00)
(8,  1, '7771000000019', 'Arroz Grano de Oro 1 kg',            3,  9.50, 28.50),
(8,  2, '7771000000026', 'Aceite Fino Girasol 900 ml',         3, 15.00, 45.00),
(8, 14, '7771000000149', 'Huevos Frescos Maple x30',           2, 34.00, 68.00),
(8, 22, '7771000000224', 'Jugo Del Valle Durazno 1 L',         1, 10.50, 10.50);

-- 8 comprobantes históricos (T-000001 .. F-000008)
INSERT INTO comprobante (
    id_venta, tipo, numero, fecha_emision, monto_total,
    nit_cliente, razon_social, codigo_control, codigo_autorizacion, leyenda_pie
) VALUES
(1, 'TICKET',  'T-000001', DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR,  48.00,
 NULL,         NULL,                      NULL,             NULL,            'Gracias por su compra. ¡Vuelva pronto!'),
(2, 'FACTURA', 'F-000002', DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 4 HOUR,  99.00,
 '4812345012', 'MAMANI QUISPE CARLOS',    'A1-4F-9C-20-7E', '4184010000124', NULL),
(3, 'TICKET',  'T-000003', DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 3 HOUR,  53.50,
 NULL,         NULL,                      NULL,             NULL,            'Gracias por su compra. ¡Vuelva pronto!'),
(4, 'FACTURA', 'F-000004', DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 2 HOUR,  96.00,
 '1028475021', 'IMPORTADORA ROJAS S.R.L.','B7-2D-11-8A-3F', '4184010000125', NULL),
(5, 'TICKET',  'T-000005', DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 5 HOUR,  42.50,
 NULL,         NULL,                      NULL,             NULL,            'Gracias por su compra. ¡Vuelva pronto!'),
(6, 'FACTURA', 'F-000006', DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 4 HOUR,  76.00,
 '5923456018', 'VARGAS MORALES LUCIA',    'C9-6E-44-1B-5D', '4184010000126', NULL),
(7, 'TICKET',  'T-000007', DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR,  66.00,
 NULL,         NULL,                      NULL,             NULL,            'Gracias por su compra. ¡Vuelva pronto!'),
(8, 'FACTURA', 'F-000008', DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 2 HOUR, 137.00,
 '3145890019', 'DISTRIBUIDORA TORREZ',    'D4-8A-72-3C-9B', '4184010000127', NULL);

-- 2 cierres de caja históricos
INSERT INTO cierre_caja (
    id_apertura, fecha_cierre, monto_inicial,
    total_efectivo, total_tarjeta, total_qr,
    total_general, efectivo_esperado, cantidad_ventas
) VALUES
(1, DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 1 HOUR, 500.00,
    144.00,  99.00, 53.50, 296.50, 644.00, 4),
(2, DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 1 HOUR, 600.00,
    108.50, 137.00, 76.00, 321.50, 708.50, 4);
