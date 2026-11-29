-- Contraseñas cifradas con BCrypt (nunca se guardan en texto plano)
-- admin   / admin   -> rol ADMIN   (administra planes, clientes y ventas)
-- cliente / cliente -> rol USER (paciente: puede ver el catálogo y registrar compras)
INSERT INTO usuarios (username, password, rol) VALUES
('admin', '$2a$10$56XfM.KSvaDA1IFHKTZNa.AvTplmtzAKILXHrUQSKNezQ9TL8ZcXu', 'ADMIN'),
('cliente', '$2a$10$c5WHd0xE0j9pqTjFCSLcGeWKOGSqmBvjnv299ndpNT9fBnybOpBJG', 'USER');
