-- PROYECTO VETERINARIA GARRAS Y BIGOTES
-- Base de datos MySQL

CREATE DATABASE IF NOT EXISTS vetgarrasybigotes
CHARACTER SET utf8mb4
COLLATE utf8mb4_spanish_ci;

USE vetgarrasybigotes;

-- TABLA TIPO DE MASCOTA

CREATE TABLE tipo_mascota (
    id_tipo INT PRIMARY KEY,
    descripcion VARCHAR(30) NOT NULL
);

INSERT INTO tipo_mascota (id_tipo, descripcion)
VALUES (1, 'Perro'),
       (2, 'Gato');

-- TABLA PROPIETARIO

CREATE TABLE propietario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    rut VARCHAR(12) NOT NULL UNIQUE,
    telefono VARCHAR(20) NOT NULL
);

-- TABLA MASCOTA

CREATE TABLE mascota (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    peso DOUBLE NOT NULL,
    id_propietario INT NOT NULL,
    vacunas_al_dia BOOLEAN NOT NULL,
    consulta_agendada BOOLEAN NOT NULL,
    id_tipo INT NOT NULL,

    CONSTRAINT fk_mascota_propietario
        FOREIGN KEY (id_propietario)
        REFERENCES propietario(id),

    CONSTRAINT fk_mascota_tipo
        FOREIGN KEY (id_tipo)
        REFERENCES tipo_mascota(id_tipo)
);

-- PROPIETARIOS DE PRUEBA (DATOS FICTICIOS)

INSERT INTO propietario (nombre, rut, telefono)
VALUES
    ('Maria Perez', '11111111-1', '900000001'),
    ('Carlos Soto', '22222222-2', '900000002'),
    ('Andrea Silva', '33333333-3', '900000003');

-- MASCOTAS DE PRUEBA

INSERT INTO mascota
(nombre, peso, id_propietario, vacunas_al_dia,
 consulta_agendada, id_tipo)
VALUES
    ('Max', 12.5, 1, TRUE, TRUE, 1),
    ('Luna', 4.2, 1, FALSE, TRUE, 2),
    ('Rocky', 18.5, 2, FALSE, FALSE, 1),
    ('Michi', 3.8, 3, TRUE, TRUE, 2),
    ('Toby', 9.5, 1, TRUE, TRUE, 1);

-- CONSULTAS DE VERIFICACION

SELECT * FROM tipo_mascota;

SELECT * FROM propietario;

SELECT * FROM mascota;

-- CONSULTA CON RELACIONES

SELECT
    m.id,
    m.nombre,
    m.peso,
    p.nombre AS propietario,
    p.rut,
    p.telefono,
    m.vacunas_al_dia,
    m.consulta_agendada,
    t.descripcion AS tipo
FROM mascota m
INNER JOIN propietario p
    ON m.id_propietario = p.id
INNER JOIN tipo_mascota t
    ON m.id_tipo = t.id_tipo
ORDER BY m.id;