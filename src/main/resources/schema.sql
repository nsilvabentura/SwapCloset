-- Limpiar tablas anteriores si existen
DROP TABLE IF EXISTS notificaciones, valoraciones, mensajes, solicitudes, fotos_prendas, prendas, categorias, usuarios_estilos, estilos, usuarios CASCADE;
DROP TABLE IF EXISTS solicitud, prenda, perfil, categoria CASCADE;

-- 1. Usuarios
CREATE TABLE usuarios (
id_usuario BIGSERIAL PRIMARY KEY,
username VARCHAR(50) NOT NULL UNIQUE,
email VARCHAR(120) NOT NULL UNIQUE,
password VARCHAR(255) NOT NULL,
nombre VARCHAR(100) NOT NULL,
apellidos VARCHAR(100) NOT NULL,
ciudad VARCHAR(100) NOT NULL,
fecha_nacimiento DATE NOT NULL,
biografia VARCHAR(255),
talla_camiseta VARCHAR(5),
talla_pantalon INTEGER,
talla_calzado INTEGER,
rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO',
activo BOOLEAN NOT NULL DEFAULT TRUE,
creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
actualizado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 2. Estilos
CREATE TABLE estilos (
id_estilo BIGSERIAL PRIMARY KEY,
nombre VARCHAR(50) NOT NULL UNIQUE,
descripcion VARCHAR(200)
);

-- 3. Relación N:M usuarios_estilos
CREATE TABLE usuarios_estilos (
id_usuario BIGINT NOT NULL REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
id_estilo BIGINT NOT NULL REFERENCES estilos(id_estilo) ON DELETE CASCADE,
PRIMARY KEY (id_usuario, id_estilo)
);

-- 4. Categorías
CREATE TABLE categorias (
id_categoria BIGSERIAL PRIMARY KEY,
nombre VARCHAR(60) NOT NULL UNIQUE,
descripcion VARCHAR(255),
icono VARCHAR(50) NOT NULL,
color VARCHAR(20) NOT NULL
);

-- 5. Prendas
CREATE TABLE prendas (
id_prenda BIGSERIAL PRIMARY KEY,
titulo VARCHAR(150) NOT NULL,
descripcion VARCHAR(255) NOT NULL,
marca VARCHAR(100),
talla VARCHAR(20) NOT NULL,
estado_uso VARCHAR(30) NOT NULL,
modalidad VARCHAR(20) NOT NULL,
estado_publicacion VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
id_propietario BIGINT NOT NULL REFERENCES usuarios(id_usuario),
id_categoria BIGINT NOT NULL REFERENCES categorias(id_categoria),
creado_en TIMESTAMP NOT NULL DEFAULT NOW(),
actualizado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 6. Fotos de prendas
CREATE TABLE fotos_prendas (
id_foto BIGSERIAL PRIMARY KEY,
nombre_original VARCHAR(255) NOT NULL,
clave_disco VARCHAR(255) NOT NULL UNIQUE,
tipo_mime VARCHAR(50) NOT NULL,
tamano_bytes BIGINT NOT NULL,
orden INTEGER NOT NULL,
id_prenda BIGINT NOT NULL REFERENCES prendas(id_prenda) ON DELETE CASCADE,
subida_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 7. Solicitudes
CREATE TABLE solicitudes (
id_solicitud BIGSERIAL PRIMARY KEY,
tipo VARCHAR(20) NOT NULL,
estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
id_solicitante BIGINT NOT NULL REFERENCES usuarios(id_usuario),
id_prenda_solicitada BIGINT NOT NULL REFERENCES prendas(id_prenda),
id_prenda_ofrecida BIGINT REFERENCES prendas(id_prenda),
fecha_inicio DATE,
fecha_fin DATE,
aviso_vencimiento_enviado BOOLEAN NOT NULL DEFAULT FALSE,
aviso_retraso_enviado BOOLEAN NOT NULL DEFAULT FALSE,
creada_en TIMESTAMP NOT NULL DEFAULT NOW(),
actualizada_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 8. Mensajes
CREATE TABLE mensajes (
id_mensaje BIGSERIAL PRIMARY KEY,
contenido VARCHAR(1000) NOT NULL,
id_solicitud BIGINT NOT NULL REFERENCES solicitudes(id_solicitud) ON DELETE CASCADE,
id_autor BIGINT NOT NULL REFERENCES usuarios(id_usuario),
enviado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 9. Valoraciones
CREATE TABLE valoraciones (
id_valoracion BIGSERIAL PRIMARY KEY,
puntuacion INTEGER NOT NULL,
comentario VARCHAR(500),
id_solicitud BIGINT NOT NULL REFERENCES solicitudes(id_solicitud),
id_evaluador BIGINT NOT NULL REFERENCES usuarios(id_usuario),
id_evaluado BIGINT NOT NULL REFERENCES usuarios(id_usuario),
creada_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 10. Notificaciones
CREATE TABLE notificaciones (
id_notificacion BIGSERIAL PRIMARY KEY,
id_destinatario BIGINT NOT NULL REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
tipo VARCHAR(40) NOT NULL,
mensaje VARCHAR(300) NOT NULL,
recurso VARCHAR(30) NOT NULL,
recurso_id BIGINT NOT NULL,
leida BOOLEAN NOT NULL DEFAULT FALSE,
creada_en TIMESTAMP NOT NULL DEFAULT NOW()
);

-- DATOS DE PRUEBA (la contraseña de todos es: password)
INSERT INTO estilos (nombre, descripcion) VALUES
('Vintage', 'Prendas retro y de segunda mano con historia'),
('Streetwear', 'Ropa urbana, sudaderas y zapatillas'),
('Casual', 'Básicos cómodos para el día a día'),
('Boho', 'Estampados fluidos y tejidos naturales'),
('Elegante', 'Ropa formal y de eventos');

INSERT INTO categorias (nombre, descripcion, icono, color) VALUES
('Camisetas', 'Camisetas y tops', 'shirt', '#FF6B6B'),
('Pantalones', 'Vaqueros, chinos y pantalones', 'trousers', '#4ECDC4'),
('Chaquetas', 'Abrigos, cazadoras y blazers', 'jacket', '#45B7D1'),
('Vestidos', 'Vestidos cortos y largos', 'dress', '#F7B731'),
('Calzado', 'Zapatillas, botas y zapatos', 'shoe', '#A55EEA');

INSERT INTO usuarios (username, email, password, nombre, apellidos, ciudad, fecha_nacimiento, biografia, talla_camiseta, talla_pantalon, talla_calzado, rol) VALUES
('mariana', 'mariana@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Mariana', 'López', 'Sevilla', '2002-05-14', 'Amante de la moda vintage y sostenible', 'M', 38, 39, 'USUARIO'),
('carlos', 'carlos@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Carlos', 'Ruiz', 'Sevilla', '2001-09-22', 'Coleccionista de chaquetas retro', 'L', 42, 43, 'USUARIO'),
('admin', 'admin@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Admin', 'SwapCloset', 'Sevilla', '1998-01-10', 'Administrador de la plataforma', 'M', 40, 41, 'ADMIN');

INSERT INTO usuarios_estilos (id_usuario, id_estilo) VALUES
(1, 1), (1, 3),
(2, 1), (2, 2),
(3, 3);

INSERT INTO prendas (titulo, descripcion, marca, talla, estado_uso, modalidad, estado_publicacion, id_propietario, id_categoria) VALUES
('Cazadora Vaquera Oversize', 'Cazadora denim azul claro estilo años 90', 'Levi''s', 'M', 'COMO_NUEVA', 'AMBAS', 'DISPONIBLE', 1, 3),
('Sudadera Vintage Nike', 'Sudadera gris bordada en perfecto estado', 'Nike', 'L', 'BUEN_ESTADO', 'INTERCAMBIO', 'DISPONIBLE', 2, 1),
('Vestido Floral Verano', 'Vestido midi con estampado de flores', 'Zara', 'S', 'NUEVA_CON_ETIQUETA', 'PRESTAMO', 'DISPONIBLE', 1, 4);