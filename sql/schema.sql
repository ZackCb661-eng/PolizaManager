CREATE DATABASE IF NOT EXISTS gestor_polizas
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestor_polizas;

CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(30) DEFAULT '',
    correo VARCHAR(150) DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vehiculos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    numero_serie VARCHAR(30) NOT NULL,
    placa VARCHAR(20) NOT NULL,
    marca VARCHAR(70) NOT NULL,
    modelo VARCHAR(70) NOT NULL,
    CONSTRAINT uk_vehiculos_serie UNIQUE (numero_serie),
    CONSTRAINT fk_vehiculos_cliente FOREIGN KEY (cliente_id)
      REFERENCES clientes(id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS aseguradoras (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS coberturas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(200) DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS polizas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_poliza VARCHAR(50) NOT NULL,
    cliente_id INT NOT NULL,
    vehiculo_id INT NOT NULL,
    aseguradora_id INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    CONSTRAINT uk_polizas_numero UNIQUE (numero_poliza),
    CONSTRAINT fk_polizas_cliente FOREIGN KEY (cliente_id)
      REFERENCES clientes(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_polizas_vehiculo FOREIGN KEY (vehiculo_id)
      REFERENCES vehiculos(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_polizas_aseguradora FOREIGN KEY (aseguradora_id)
      REFERENCES aseguradoras(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_polizas_fechas CHECK (fecha_vencimiento > fecha_inicio)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS poliza_cobertura (
    poliza_id INT NOT NULL,
    cobertura_id INT NOT NULL,
    PRIMARY KEY (poliza_id, cobertura_id),
    FOREIGN KEY (poliza_id) REFERENCES polizas(id) ON DELETE RESTRICT,
    FOREIGN KEY (cobertura_id) REFERENCES coberturas(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    poliza_id INT NOT NULL,
    fecha_pago DATE NOT NULL,
    monto DECIMAL(12,2) NOT NULL,
    referencia VARCHAR(90),
    CONSTRAINT chk_pagos_positivos CHECK (monto > 0),
    CONSTRAINT fk_pagos_poliza FOREIGN KEY (poliza_id)
      REFERENCES polizas(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO aseguradoras(nombre) VALUES
  ('Aseguradora Uno'), ('Aseguradora Dos'), ('Aseguradora Tres')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO coberturas(nombre, descripcion) VALUES
  ('Responsabilidad civil', 'Proteccion por daños a terceros'),
  ('Daños materiales', 'Proteccion por daños al vehiculo'),
  ('Robo total', 'Proteccion contra robo del vehiculo'),
  ('Gastos medicos', 'Gastos medicos de ocupantes')
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion);
