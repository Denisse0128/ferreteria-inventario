-- ATENCION: borra la base anterior y la vuelve a crear (solo datos de prueba)
USE master;
GO
IF DB_ID('ferreteria_inventario') IS NOT NULL
BEGIN
    ALTER DATABASE ferreteria_inventario SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE ferreteria_inventario;
END
GO
CREATE DATABASE ferreteria_inventario;
GO

USE ferreteria_inventario;
GO

-- 1. Categorias
CREATE TABLE categoria (
    id_categoria BIGINT IDENTITY(1,1) PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(200) NULL,
    activo BIT NOT NULL DEFAULT 1
);

-- 2. Proveedores
CREATE TABLE proveedor (
    id_proveedor BIGINT IDENTITY(1,1) PRIMARY KEY,
    ruc VARCHAR(15) NOT NULL UNIQUE,
    razon_social VARCHAR(120) NOT NULL,
    telefono VARCHAR(20) NULL,
    correo VARCHAR(100) NULL,
    direccion VARCHAR(180) NULL,
    activo BIT NOT NULL DEFAULT 1
);

-- 3. Usuarios
CREATE TABLE usuario (
    id_usuario BIGINT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    rol VARCHAR(25) NOT NULL,
    activo BIT NOT NULL DEFAULT 1,
    CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMINISTRADOR', 'ALMACENERO'))
);

-- 4. Productos
-- Secuencia para permitir batching de Hibernate (allocationSize = 50)
CREATE SEQUENCE seq_producto AS BIGINT START WITH 100 INCREMENT BY 50;

CREATE TABLE producto (
    id_producto BIGINT NOT NULL DEFAULT (NEXT VALUE FOR seq_producto) PRIMARY KEY,
    sku VARCHAR(40) NOT NULL UNIQUE,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    activo BIT NOT NULL DEFAULT 1,
    id_categoria BIGINT NOT NULL,
    CONSTRAINT chk_producto_precio CHECK (precio_unitario >= 0),
    CONSTRAINT chk_producto_stock CHECK (stock_actual >= 0 AND stock_minimo >= 0),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria(id_categoria)
);

CREATE INDEX idx_producto_stock ON producto(stock_actual, stock_minimo);

-- 5. Movimientos
CREATE TABLE movimiento (
    id_movimiento BIGINT IDENTITY(1,1) PRIMARY KEY,
    tipo_movimiento VARCHAR(15) NOT NULL,
    fecha_movimiento DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    cantidad INT NOT NULL,
    observacion VARCHAR(250) NULL,
    id_producto BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    CONSTRAINT chk_movimiento_tipo CHECK (tipo_movimiento IN ('ENTRADA', 'SALIDA')),
    CONSTRAINT chk_movimiento_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_movimiento_producto FOREIGN KEY (id_producto)
        REFERENCES producto(id_producto),
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario(id_usuario)
);

CREATE INDEX idx_movimiento_fecha ON movimiento(fecha_movimiento);

-- 6. Subtipo Entrada
CREATE TABLE movimiento_entrada (
    id_movimiento BIGINT PRIMARY KEY,
    id_proveedor BIGINT NOT NULL,
    numero_guia VARCHAR(40) NULL,
    CONSTRAINT fk_entrada_movimiento FOREIGN KEY (id_movimiento)
        REFERENCES movimiento(id_movimiento) ON DELETE CASCADE,
    CONSTRAINT fk_entrada_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedor(id_proveedor)
);

-- 7. Subtipo Salida
CREATE TABLE movimiento_salida (
    id_movimiento BIGINT PRIMARY KEY,
    motivo VARCHAR(100) NOT NULL,
    destino VARCHAR(120) NULL,
    CONSTRAINT fk_salida_movimiento FOREIGN KEY (id_movimiento)
        REFERENCES movimiento(id_movimiento) ON DELETE CASCADE
);
GO

INSERT INTO categoria (nombre, descripcion, activo) VALUES
('Herramientas Manuales', 'Martillos, llaves, alicates y destornilladores', 1),
('Fijaciones y Tornilleria', 'Pernos, tarugos, clavos y anclajes', 1),
('Pinturas y Acabados', 'Latex, esmaltes, solventes y rodillos', 1),
('Gasfiteria', 'Tuberias PVC, valvulas, cintas y conexiones', 1);

INSERT INTO proveedor (ruc, razon_social, telefono, correo, direccion, activo) VALUES
('20100123451', 'Distribuidora Ferretera Lima S.A.C.', '014521100', 'ventas@ferrelima.pe', 'Av. Argentina 1420, Lima', 1),
('20512398764', 'Pernos y Anclajes del Norte E.I.R.L.', '015389021', 'contacto@pernosnorte.pe', 'Av. Alfredo Mendiola 3210, Lima', 1),
('20600445512', 'Pinturas Industriales Andinas S.A.', '013627840', 'pedidos@pinturasandinas.pe', 'Carretera Central Km 4.5, Ate', 1);

INSERT INTO usuario (username, password, nombre_completo, rol, activo) VALUES
('admin_ferre', '$2a$10$EjemploHashBCryptAdminParaPruebas1234567890123456', 'Milton Jimenez', 'ADMINISTRADOR', 1),
('almacen_ferre', '$2a$10$EjemploHashBCryptAlmacenParaPruebas12345678901234', 'Operador Almacen', 'ALMACENERO', 1);

INSERT INTO producto (id_producto, sku, nombre, descripcion, precio_unitario, stock_actual, stock_minimo, activo, id_categoria) VALUES
(1, 'FER-MART-01', 'Martillo carpintero mango fibra 16oz', 'Cabeza de acero forjado con mango antideslizante', 28.50, 4, 10, 1, 1),
(2, 'FER-PERN-02', 'Caja perno hexagonal 3/8 x 2 pulg (100 und)', 'Acero zincado para estructuras y madera', 34.00, 3, 8, 1, 2),
(3, 'FER-PINT-03', 'Pintura latex lavable blanco 1 galon', 'Acabado mate interior y exterior', 52.00, 25, 10, 1, 3),
(4, 'FER-GASF-04', 'Valvula esferica bronce 1/2 pulg', 'Rosca NPT para agua fria y caliente', 19.50, 18, 8, 1, 4),
(5, 'FER-HERR-05', 'Juego destornilladores aislados 6 piezas', 'Punta imantada hasta 1000V', 45.00, 6, 6, 1, 1);

INSERT INTO movimiento (tipo_movimiento, fecha_movimiento, cantidad, observacion, id_producto, id_usuario) VALUES
('ENTRADA', '2026-12-01 09:00:00', 14, 'Ingreso inicial de martillos', 1, 1),
('SALIDA',  '2026-12-02 15:30:00', 10, 'Despacho por venta en mostrador', 1, 2),
('ENTRADA', '2026-12-03 10:15:00', 8,  'Reposicion de pernos hexagonales', 2, 1),
('SALIDA',  '2026-12-04 17:00:00', 5,  'Salida para pedido de obra local', 2, 2);

INSERT INTO movimiento_entrada (id_movimiento, id_proveedor, numero_guia) VALUES
(1, 1, 'G001-000101'),
(3, 2, 'G002-000412');

INSERT INTO movimiento_salida (id_movimiento, motivo, destino) VALUES
(2, 'VENTA_MOSTRADOR', 'Cliente mostrador'),
(4, 'PEDIDO_OBRA', 'Cliente contratista local');
GO


-- 1. Ver catálogos y usuarios
SELECT * FROM categoria;
SELECT * FROM proveedor;
SELECT id_usuario, username, nombre_completo, rol, activo FROM usuario;

-- 2. Ver productos y comprobar cuáles están en alerta de bajo stock
SELECT
    p.id_producto,
    p.sku,
    p.nombre,
    c.nombre AS categoria,
    p.precio_unitario,
    p.stock_actual,
    p.stock_minimo,
    CASE WHEN p.stock_actual <= p.stock_minimo THEN 'BAJO STOCK' ELSE 'OK' END AS estado_stock
FROM producto p
INNER JOIN categoria c ON p.id_categoria = c.id_categoria
ORDER BY p.stock_actual ASC;

-- 3. Ver movimientos generales, entradas y salidas
SELECT * FROM movimiento ORDER BY id_movimiento;
SELECT * FROM movimiento_entrada ORDER BY id_movimiento;
SELECT * FROM movimiento_salida ORDER BY id_movimiento;

-- 4. Vista consolidada de entradas con proveedor y salidas con motivo/destino
SELECT
    m.id_movimiento,
    m.tipo_movimiento,
    m.fecha_movimiento,
    p.sku,
    p.nombre AS producto,
    m.cantidad,
    u.username AS usuario,
    pr.razon_social AS proveedor,
    me.numero_guia,
    ms.motivo,
    ms.destino,
    m.observacion
FROM movimiento m
INNER JOIN producto p ON m.id_producto = p.id_producto
INNER JOIN usuario u ON m.id_usuario = u.id_usuario
LEFT JOIN movimiento_entrada me ON m.id_movimiento = me.id_movimiento
LEFT JOIN proveedor pr ON me.id_proveedor = pr.id_proveedor
LEFT JOIN movimiento_salida ms ON m.id_movimiento = ms.id_movimiento
ORDER BY m.id_movimiento;