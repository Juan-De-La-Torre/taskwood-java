-- Script de base de datos del modulo de inventario de Taskwood (MySQL 8 / MariaDB 10.5+)
-- Ejecutar: mysql -u root -p < database/taskwood.sql
CREATE DATABASE IF NOT EXISTS taskwood CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taskwood;

DROP TABLE IF EXISTS productos;
CREATE TABLE productos (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(120) NOT NULL,
    categoria VARCHAR(20)  NOT NULL,
    stock     INT          NOT NULL CHECK (stock >= 0),
    minimo    INT          NOT NULL CHECK (minimo >= 0),
    creado    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT INTO productos (nombre, categoria, stock, minimo) VALUES
    ('Tablero MDF 15mm', 'Madera',    4,  5),
    ('Bisagra de cierre suave', 'Herrajes', 120, 30),
    ('Barniz transparente 1L', 'Acabados', 18, 10),
    ('Colchon semiortopedico', 'Colchones', 3, 3);

-- Usuario dedicado (recomendado en lugar de root). Cambie la clave antes de usarlo.
-- CREATE USER 'taskwood'@'localhost' IDENTIFIED BY 'CambiarEstaClave';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON taskwood.* TO 'taskwood'@'localhost';
