-- ============================================================
-- NutriVida - Script para crear y poblar la base de datos
-- Mismo contenido que las migraciones Flyway V1 a V8.
-- Solo es necesario si se quiere crear la base a mano en phpMyAdmin:
-- al ejecutar el backend, Flyway hace esto automáticamente.
-- ============================================================

CREATE DATABASE IF NOT EXISTS nutrivida_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE nutrivida_db;

-- V1__crea_tabla_productos.sql
CREATE TABLE productos (
                           id INT NOT NULL AUTO_INCREMENT,
                           nombre VARCHAR(100) NOT NULL,
                           icono VARCHAR(10),
                           resumen VARCHAR(255) NOT NULL,
                           descripcion VARCHAR(1000) NOT NULL,
                           precio INT NOT NULL,
                           imagen VARCHAR(255),
                           PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- V2__inserta_productos.sql
INSERT INTO productos (nombre, icono, resumen, descripcion, precio, imagen) VALUES
                                                                                ('Plan de pérdida de peso', '🌿', 'Enfocado en reducir grasa corporal de manera saludable y sostenible, sin dietas extremas.', 'Programa nutricional enfocado en reducir grasa corporal de manera saludable y sostenible, evitando dietas extremas y adaptándose a las necesidades y estilo de vida de cada paciente.', 35000, 'plan-perdida-peso.png'),
                                                                                ('Plan control metabólico', '💧', 'Orientado a pacientes que necesitan mejorar su alimentación y controlar condiciones como diabetes o hipertensión.', 'Plan orientado a mejorar la alimentación y apoyar el control de condiciones como diabetes o hipertensión mediante recomendaciones nutricionales personalizadas.', 40000, 'plan-control-metabolico.png'),
                                                                                ('Plan nutrición deportiva', '🏋️', 'Diseñado para mejorar el rendimiento físico, aumentar masa muscular y apoyar la recomposición corporal.', 'Plan diseñado para mejorar el rendimiento físico, apoyar el aumento de masa muscular y favorecer la recomposición corporal de acuerdo con los objetivos de cada paciente.', 45000, 'plan-nutricion-deportiva.png'),
                                                                                ('Plan alimentación vegana / vegetariana', '🌱', 'Asesoría para llevar una alimentación basada en plantas de forma equilibrada, completa y segura.', 'Asesoría nutricional enfocada en llevar una alimentación basada en plantas de forma equilibrada, completa y segura, cubriendo los nutrientes necesarios para una alimentación saludable.', 38000, 'plan-vegano-vegetariano.png');

-- V3__crea_tabla_clientes.sql
CREATE TABLE clientes (
                          id INT NOT NULL AUTO_INCREMENT,
                          nombre VARCHAR(50) NOT NULL,
                          apellido VARCHAR(50) NOT NULL,
                          rut VARCHAR(12) NOT NULL,
                          fecha_nacimiento DATE NOT NULL,
                          telefono VARCHAR(12),
                          email VARCHAR(100) NOT NULL,
                          peso DOUBLE,
                          estatura INT,
                          objetivo VARCHAR(50),
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_clientes_rut (rut),
                          UNIQUE KEY uk_clientes_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- V4__inserta_clientes.sql
INSERT INTO clientes (nombre, apellido, rut, fecha_nacimiento, telefono, email, peso, estatura, objetivo) VALUES
                                                                                                              ('Ana', 'Rojas', '12.345.678-9', '1990-05-10', '+56912345678', 'ana.rojas@gmail.com', 63.0, 162, 'Bajar de peso'),
                                                                                                              ('Jorge', 'Pérez', '15.678.234-5', '1985-11-22', '+56987654321', 'jorge.perez@outlook.com', 82.0, 175, 'Controlar diabetes o hipertensión'),
                                                                                                              ('Valentina', 'Soto', '19.876.543-2', '1998-03-14', '+56923456789', 'valentina.soto@duocuc.cl', 58.5, 165, 'Mejorar rendimiento deportivo');

-- V5__crea_tabla_ventas.sql
CREATE TABLE ventas (
                        id INT NOT NULL AUTO_INCREMENT,
                        id_cliente INT NOT NULL,
                        id_producto INT NOT NULL,
                        cantidad INT NOT NULL,
                        total INT NOT NULL,
                        forma_pago VARCHAR(20) NOT NULL,
                        fecha DATE NOT NULL,
                        PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- V6__inserta_ventas.sql
INSERT INTO ventas (id_cliente, id_producto, cantidad, total, forma_pago, fecha) VALUES
                                                                                     (1, 1, 2, 70000, 'credito', '2026-11-10'),
                                                                                     (2, 2, 1, 40000, 'debito', '2026-11-10'),
                                                                                     (3, 3, 3, 135000, 'efectivo', '2026-11-10');

-- V7__crea_tabla_usuarios.sql
CREATE TABLE usuarios (
                          id INT NOT NULL AUTO_INCREMENT,
                          username VARCHAR(100) NOT NULL,
                          password VARCHAR(100) NOT NULL,
                          rol VARCHAR(20) NOT NULL,
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_usuarios_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- V8__inserta_usuarios.sql
-- Contraseñas cifradas con BCrypt (nunca se guardan en texto plano)
-- admin   / admin   -> rol ADMIN   (administra planes, clientes y ventas)
-- cliente / cliente -> rol USER (paciente: puede ver el catálogo y registrar compras)
INSERT INTO usuarios (username, password, rol) VALUES
('admin', '$2a$10$56XfM.KSvaDA1IFHKTZNa.AvTplmtzAKILXHrUQSKNezQ9TL8ZcXu', 'ADMIN'),
('cliente', '$2a$10$c5WHd0xE0j9pqTjFCSLcGeWKOGSqmBvjnv299ndpNT9fBnybOpBJG', 'USER');

