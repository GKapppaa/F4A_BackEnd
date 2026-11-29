-- Datos iniciales idempotentes. Se ejecutan en cada arranque sin duplicar filas.

-- Roles
INSERT INTO roles (nombre) VALUES ('ADMIN') ON CONFLICT (nombre) DO NOTHING;
INSERT INTO roles (nombre) VALUES ('CLIENTE') ON CONFLICT (nombre) DO NOTHING;
INSERT INTO roles (nombre) VALUES ('VENDEDOR') ON CONFLICT (nombre) DO NOTHING;

-- Catálogo: categorías
INSERT INTO categorias (nombre, descripcion) VALUES
    ('Juegos', 'Llaves digitales de videojuegos'),
    ('Software', 'Licencias de software y utilidades'),
    ('Subscripciones', 'Tarjetas de membresía y tiempo de juego'),
    ('Llaves Aleatorias', 'Random Keys')
ON CONFLICT (nombre) DO NOTHING;

-- Catálogo: plataformas
INSERT INTO plataformas (nombre) VALUES
    ('Steam'),
    ('Xbox'),
    ('PlayStation'),
    ('Nintendo'),
    ('Microsoft'),
    ('Ubisoft')
ON CONFLICT (nombre) DO NOTHING;

-- Catálogo: países
INSERT INTO paises (nombre) VALUES
    ('Chile'),
    ('Argentina'),
    ('Perú'),
    ('México'),
    ('España')
ON CONFLICT (nombre) DO NOTHING;

-- Catálogo: regiones de activación
INSERT INTO regiones_activacion (nombre) VALUES
    ('Global'),
    ('América'),
    ('Europa')
ON CONFLICT (nombre) DO NOTHING;

-- Catálogo: productos de ejemplo
INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Minecraft', 'Sandbox de construcción y aventura.', 13450, 13, TRUE,
       (SELECT id FROM categorias WHERE nombre = 'Juegos'),
       (SELECT id FROM plataformas WHERE nombre = 'Steam'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Minecraft');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Red Dead Redemption 2', 'Aventura de acción en el lejano oeste.', 18990, 17, FALSE,
       (SELECT id FROM categorias WHERE nombre = 'Juegos'),
       (SELECT id FROM plataformas WHERE nombre = 'Steam'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Red Dead Redemption 2');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'GTA VI', 'Mundo abierto y acción en Vice City.', 69990, 5, FALSE,
       (SELECT id FROM categorias WHERE nombre = 'Juegos'),
       (SELECT id FROM plataformas WHERE nombre = 'PlayStation'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'GTA VI');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Windows 11 Pro', 'Licencia digital de Windows 11 Pro.', 50000, 20, FALSE,
       (SELECT id FROM categorias WHERE nombre = 'Software'),
       (SELECT id FROM plataformas WHERE nombre = 'Microsoft'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Windows 11 Pro');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Microsoft Office 2021 Pro', 'Licencia digital de Office 2021 Pro.', 75000, 15, FALSE,
       (SELECT id FROM categorias WHERE nombre = 'Software'),
       (SELECT id FROM plataformas WHERE nombre = 'Microsoft'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Microsoft Office 2021 Pro');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Ubisoft+', 'Suscripción mensual al catálogo de Ubisoft.', 11990, 8, TRUE,
       (SELECT id FROM categorias WHERE nombre = 'Subscripciones'),
       (SELECT id FROM plataformas WHERE nombre = 'Ubisoft'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Ubisoft+');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Xbox Game Pass Ultimate', 'Suscripción mensual con catálogo de Xbox y PC.', 14990, 20, FALSE,
       (SELECT id FROM categorias WHERE nombre = 'Subscripciones'),
       (SELECT id FROM plataformas WHERE nombre = 'Xbox'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Xbox Game Pass Ultimate');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Nintendo Switch Online', 'Suscripción de 3 meses para Nintendo Switch.', 9990, 12, FALSE,
       (SELECT id FROM categorias WHERE nombre = 'Subscripciones'),
       (SELECT id FROM plataformas WHERE nombre = 'Nintendo'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'América')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Nintendo Switch Online');

INSERT INTO productos (nombre, descripcion, precio, stock, es_oferta, categoria_id, plataforma_id, region_activacion_id)
SELECT 'Steam Random Key', 'Consigue una llave de juego aleatoria para Steam.', 4990, 50, TRUE,
       (SELECT id FROM categorias WHERE nombre = 'Llaves Aleatorias'),
       (SELECT id FROM plataformas WHERE nombre = 'Steam'),
       (SELECT id FROM regiones_activacion WHERE nombre = 'Global')
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre = 'Steam Random Key');
