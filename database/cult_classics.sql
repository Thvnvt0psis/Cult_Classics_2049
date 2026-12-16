CREATE DATABASE IF NOT EXISTS cult_classics_2049
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cult_classics_2049;

CREATE TABLE genero (
    id_genero INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE pelicula (
    id_pelicula INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    ano INT NOT NULL,
    precio_base DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    director VARCHAR(100) NOT NULL,
    id_genero INT NOT NULL,
    tipo_formato ENUM('DVD', 'VHS') NOT NULL,
    region VARCHAR(20) NULL,
    incluye_extras BOOLEAN NULL,
    estado_cinta VARCHAR(40) NULL,
    es_coleccionista BOOLEAN NULL,
    CONSTRAINT fk_pelicula_genero FOREIGN KEY (id_genero)
        REFERENCES genero(id_genero)
);

INSERT INTO genero (nombre) VALUES
('Ciencia Ficcion'), ('Terror'), ('Accion'), ('Suspenso'), ('Culto');

INSERT INTO pelicula
(titulo, ano, precio_base, stock, director, id_genero, tipo_formato, region, incluye_extras, estado_cinta, es_coleccionista)
VALUES
('Blade Runner', 1982, 12000, 5, 'Ridley Scott', 1, 'DVD', 'Region 1', TRUE, NULL, NULL),
('Akira', 1988, 15000, 3, 'Katsuhiro Otomo', 1, 'VHS', NULL, NULL, 'Impecable', TRUE),
('The Thing', 1982, 11000, 4, 'John Carpenter', 2, 'DVD', 'Region 4', FALSE, NULL, NULL),
('Evil Dead II', 1987, 9500, 2, 'Sam Raimi', 2, 'VHS', NULL, NULL, 'Desgastada', FALSE),
('Pulp Fiction', 1994, 13500, 6, 'Quentin Tarantino', 5, 'DVD', 'Multiregion', TRUE, NULL, NULL),
('Robocop', 1987, 10500, 4, 'Paul Verhoeven', 3, 'VHS', NULL, NULL, 'Buena', TRUE);