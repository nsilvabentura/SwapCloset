INSERT INTO estilos (nombre, descripcion) VALUES
('Casual', 'Ropa cómoda de diario'),
('Streetwear', 'Estilo urbano y oversize'),
('Vintage', 'Prendas retro'),
('Formal', 'Ropa elegante'),
('Deportivo', 'Ropa de deporte');

INSERT INTO categorias (nombre, descripcion, icono, color) VALUES
('Camisetas y Tops', 'Camisetas y blusas', 'shirt', '#635BFF'),
('Pantalones y Jeans', 'Vaqueros y faldas', 'trousers', '#00B894'),
('Chaquetas y Abrigos', 'Cazadoras y sudaderas', 'jacket', '#FF7675'),
('Calzado', 'Zapatillas y botas', 'shoe', '#FDCB6E'),
('Accesorios', 'Bolsos y complementos', 'bag', '#0984E3');

-- Todos tienen contraseña: password
INSERT INTO usuarios (username, email, password, nombre, apellidos, ciudad, fecha_nacimiento, biografia, talla_camiseta, talla_pantalon, talla_calzado, rol) VALUES
('mariana', 'mariana@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Mariana', 'López', 'Sevilla', '2005-03-15', 'Fundadora de SwapCloset', 'S', 36, 38, 'ADMIN'),
 ('mod_ana', 'ana@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Ana', 'Martínez', 'Sevilla', '2001-07-22', 'Moderadora', 'M', 38, 39, 'MODERADOR'),
 ('carlos99', 'carlos@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Carlos', 'Gómez', 'Madrid', '1999-05-20', 'Estilo streetwear', 'L', 42, 43, 'USUARIO'),
 ('lucia_v', 'lucia@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Lucía', 'Vega', 'Sevilla', '2004-11-02', 'Moda vintage', 'S', 36, 37, 'USUARIO'),
 ('pablo_r', 'pablo@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Pablo', 'Ruiz', 'Valencia', '2002-01-10', 'Ropa deportiva', 'M', 40, 42, 'USUARIO'),
 ('elena_m', 'elena@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Elena', 'Mora', 'Sevilla', '2003-08-30', 'Estilo casual', 'M', 38, 39, 'USUARIO'),
 ('javi_s', 'javi@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Javier', 'Sanz', 'Madrid', '2000-12-12', 'Chaquetas vintage', 'XL', 44, 44, 'USUARIO'),
 ('sofia_d', 'sofia@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Sofía', 'Díaz', 'Barcelona', '2004-04-18', 'Moda circular', 'XS', 34, 36, 'USUARIO'),
 ('diego_t', 'diego@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Diego', 'Torres', 'Sevilla', '2001-09-05', 'Zapatillas', 'L', 42, 43, 'USUARIO'),
 ('clara_f', 'clara@swapcloset.es', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Clara', 'Fernández', 'Málaga', '2005-06-25', 'Ropa de fiesta', 'S', 36, 38, 'USUARIO');

INSERT INTO usuarios_estilos (id_usuario, id_estilo) VALUES
 (1, 1), (1, 3), (2, 1), (3, 2), (4, 3), (5, 5), (6, 1), (7, 2), (7, 3), (8, 4), (9, 2), (10, 4);

INSERT INTO prendas (titulo, descripcion, marca, talla, estado_uso, modalidad, estado_publicacion, id_propietario, id_categoria) VALUES
 ('Chaqueta Denim Vintage', 'Cazadora vaquera gris', 'Levis', 'M', 'COMO_NUEVA', 'AMBAS', 'DISPONIBLE', 1, 3),
 ('Top Naranja Verano', 'Top ligero de verano', 'Zara', 'S', 'BUEN_ESTADO', 'INTERCAMBIO', 'DISPONIBLE', 4, 1),
 ('Vaqueros Rectos Azules', 'Pantalón vaquero tiro alto', 'Pull&Bear', '36', 'COMO_NUEVA', 'INTERCAMBIO', 'DISPONIBLE', 1, 2),
 ('Sudadera Oversize Negra', 'Sudadera con capucha', 'Nike', 'L', 'BUEN_ESTADO', 'AMBAS', 'DISPONIBLE', 3, 3),
 ('Zapatillas Retro Blancas', 'Zapatillas clásicas', 'Adidas', '42', 'COMO_NUEVA', 'INTERCAMBIO', 'DISPONIBLE', 5, 4),
 ('Vestido Negro Cóctel', 'Ideal para eventos', 'Mango', 'S', 'NUEVA_CON_ETIQUETA', 'PRESTAMO', 'DISPONIBLE', 10, 1),
 ('Bolso Bandolera Cuero', 'Bolso marrón retro', 'Parfois', 'UNICA', 'BUEN_ESTADO', 'AMBAS', 'DISPONIBLE', 6, 5),
 ('Cazadora Biker Efecto Piel', 'Chaqueta negra', 'Bershka', 'M', 'USADA', 'INTERCAMBIO', 'RESERVADA', 7, 3),
 ('Pantalón Cargo Verde', 'Pantalón con bolsillos', 'Stradivarius', '38', 'COMO_NUEVA', 'PRESTAMO', 'PRESTADA', 8, 2),
 ('Camiseta Básica Blanca', 'Sin fotos todavía', 'Uniqlo', 'M', 'NUEVA_CON_ETIQUETA', 'INTERCAMBIO', 'BORRADOR', 9, 1);

INSERT INTO fotos_prendas (nombre_original, clave_disco, tipo_mime, tamano_bytes, orden, id_prenda) VALUES
('chaqueta.jpg', 'demo-chaqueta.jpg', 'image/jpeg', 204800, 1, 1),
('top.jpg', 'demo-top.jpg', 'image/jpeg', 180500, 1, 2),
('vaqueros.jpg', 'demo-vaqueros.jpg', 'image/jpeg', 220100, 1, 3),
('sudadera.jpg', 'demo-sudadera.jpg', 'image/jpeg', 310000, 1, 4),
('zapatillas.jpg', 'demo-zapatillas.jpg', 'image/jpeg', 290400, 1, 5),
('vestido.jpg', 'demo-vestido.jpg', 'image/jpeg', 250000, 1, 6),
('bolso.jpg', 'demo-bolso.jpg', 'image/jpeg', 195000, 1, 7),
('biker.jpg', 'demo-biker.jpg', 'image/jpeg', 275000, 1, 8),
('cargo.jpg', 'demo-cargo.jpg', 'image/jpeg', 215000, 1, 9);

INSERT INTO solicitudes (tipo, estado, id_solicitante, id_prenda_solicitada, id_prenda_ofrecida, fecha_inicio, fecha_fin, creada_en) VALUES
('INTERCAMBIO', 'PENDIENTE', 4, 1, 2, NULL, NULL, CURRENT_TIMESTAMP),
('INTERCAMBIO', 'PENDIENTE', 3, 2, 4, NULL, NULL, CURRENT_TIMESTAMP),
('PRESTAMO', 'PENDIENTE', 6, 6, NULL, CURRENT_DATE + 2, CURRENT_DATE + 7, CURRENT_TIMESTAMP),
('INTERCAMBIO', 'ACEPTADA', 1, 8, 3, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '1 day'),
('PRESTAMO', 'ACEPTADA', 4, 9, NULL, CURRENT_DATE - 5, CURRENT_DATE + 1, CURRENT_TIMESTAMP - INTERVAL '5 days'),
('PRESTAMO', 'ACEPTADA', 5, 7, NULL, CURRENT_DATE - 10, CURRENT_DATE - 2, CURRENT_TIMESTAMP - INTERVAL '10 days'),
('INTERCAMBIO', 'PENDIENTE', 7, 5, 4, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '9 days'),
('INTERCAMBIO', 'FINALIZADA', 3, 1, 4, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '15 days'),
('INTERCAMBIO', 'RECHAZADA', 8, 2, 7, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '3 days'),
('PRESTAMO', 'CANCELADA', 9, 6, NULL, CURRENT_DATE + 5, CURRENT_DATE + 10, CURRENT_TIMESTAMP - INTERVAL '2 days');

INSERT INTO mensajes (contenido, id_solicitud, id_autor) VALUES
('Hola! Me encanta tu chaqueta, ¿te interesa mi top?', 1, 4),
('Hola Lucía! Sí, tiene muy buena pinta.', 1, 1),
('Genial, quedamos mañana para el cambio.', 4, 1);

INSERT INTO valoraciones (puntuacion, comentario, id_solicitud, id_evaluador, id_evaluado) VALUES
(5, 'Todo perfecto, la chaqueta está impecable!', 8, 3, 1),
(5, 'Muy puntual y majísimo, repetiría sin duda.', 8, 1, 3);

INSERT INTO notificaciones (id_destinatario, tipo, mensaje, recurso, recurso_id, leida) VALUES
(1, 'NUEVA_SOLICITUD', 'Lucía te ha propuesto un intercambio por Chaqueta Denim Vintage', 'SOLICITUD', 1, FALSE),
(1, 'NUEVO_MENSAJE', 'Tienes un nuevo mensaje en tu solicitud #1', 'SOLICITUD', 1, FALSE),
(3, 'NUEVA_VALORACION', 'Mariana te ha valorado con 5 estrellas', 'VALORACION', 2, TRUE);