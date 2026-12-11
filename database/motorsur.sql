DROP DATABASE IF EXISTS motorsur_db;
CREATE DATABASE motorsur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE motorsur_db;

CREATE TABLE propietario (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE vehiculo (
    patente VARCHAR(6) PRIMARY KEY,
    tipo ENUM('AUTO', 'MOTOCICLETA', 'CAMION') NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio_fabricacion INT NOT NULL,
    kilometraje INT NOT NULL,
    estado ENUM('RECIBIDO', 'EN_REPARACION', 'LISTO', 'ENTREGADO') NOT NULL DEFAULT 'RECIBIDO',
    rut_propietario VARCHAR(12) NOT NULL,
    -- Atributos propios de Auto (C1)
    cantidad_puertas INT NULL,
    combustible VARCHAR(20) NULL,
    -- Atributos propios de Motocicleta (C1)
    cilindrada INT NULL,
    tipo_uso VARCHAR(20) NULL,
    -- Atributos propios de Camion (C1)
    capacidad_carga DECIMAL(5,2) NULL,
    cantidad_ejes INT NULL,
    CONSTRAINT fk_vehiculo_propietario FOREIGN KEY (rut_propietario)
        REFERENCES propietario(rut) ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT INTO propietario (rut, nombre_completo, telefono) VALUES
('12345678-9', 'Carlos Mendoza Silva', '987654321'),
('15987654-3', 'María Fernanda Rojas', '912345678'),
('18456123-K', 'Jorge Luis Contreras', '955443322');

INSERT INTO vehiculo (patente, tipo, marca, modelo, anio_fabricacion, kilometraje, estado, rut_propietario, cantidad_puertas, combustible, cilindrada, tipo_uso, capacidad_carga, cantidad_ejes) VALUES
('BCDF12', 'AUTO', 'Toyota', 'Corolla', 2021, 35000, 'RECIBIDO', '12345678-9', 4, 'BENCINA', NULL, NULL, NULL, NULL),
('AB1234', 'AUTO', 'Hyundai', 'Ioniq 5', 2023, 12000, 'EN_REPARACION', '15987654-3', 5, 'ELECTRICO', NULL, NULL, NULL, NULL),
('GHJ89', 'MOTOCICLETA', 'Yamaha', 'MT-07', 2022, 8500, 'LISTO', '12345678-9', NULL, NULL, 689, 'DEPORTIVA', NULL, NULL),
('KLMN45', 'CAMION', 'Volvo', 'FH16', 2020, 145000, 'RECIBIDO', '18456123-K', NULL, NULL, NULL, NULL, 32.50, 4);
