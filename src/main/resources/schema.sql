-- =====================================================================
-- SwapCloset · Esquema de la base de datos (PostgreSQL 16)
-- Se ejecuta solo al arrancar la app (spring.sql.init.mode = always)
-- =====================================================================

-- Borrar las tablas si ya existen (para empezar siempre desde cero)
DROP TABLE IF EXISTS notificaciones, valoraciones, mensajes, solicitudes, fotos_prendas, prendas, categorias, usuarios_estilos, estilos, usuarios CASCADE;

-- ---------------------------------------------------------------------
-- 1. Usuarios
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
                          id_usuario       BIGSERIAL PRIMARY KEY,
                          username         VARCHAR(50)  NOT NULL UNIQUE,
                          email            VARCHAR(120) NOT NULL UNIQUE,
                          password         VARCHAR(255) NOT NULL,
                          nombre           VARCHAR(100) NOT NULL,
                          apellidos        VARCHAR(100) NOT NULL,
                          ciudad           VARCHAR(100) NOT NULL,
                          fecha_nacimiento DATE         NOT NULL,
                          biografia        VARCHAR(255),
                          talla_camiseta   VARCHAR(5),
                          talla_pantalon   INTEGER,
                          talla_calzado    INTEGER,
                          rol              VARCHAR(20)  NOT NULL DEFAULT 'USUARIO',
                          activo           BOOLEAN      NOT NULL DEFAULT TRUE,
                          creado_en        TIMESTAMP    NOT NULL DEFAULT NOW(),
                          actualizado_en   TIMESTAMP    NOT NULL DEFAULT NOW(),
    -- RN-02: tallas válidas
                          CONSTRAINT ck_usuarios_talla_camiseta CHECK (talla_camiseta IN ('XS', 'S', 'M', 'L', 'XL', 'XXL')),
                          CONSTRAINT ck_usuarios_talla_pantalon CHECK (talla_pantalon BETWEEN 34 AND 50),
                          CONSTRAINT ck_usuarios_talla_calzado  CHECK (talla_calzado BETWEEN 35 AND 46),
                          CONSTRAINT ck_usuarios_rol            CHECK (rol IN ('USUARIO', 'MODERADOR', 'ADMIN'))
);

-- ---------------------------------------------------------------------
-- 2. Estilos (casual, vintage...)
-- ---------------------------------------------------------------------
CREATE TABLE estilos (
                         id_estilo   BIGSERIAL PRIMARY KEY,
                         nombre      VARCHAR(50) NOT NULL UNIQUE,
                         descripcion VARCHAR(200)
);

-- ---------------------------------------------------------------------
-- 3. Usuarios <-> Estilos (N:M con tabla intermedia)
-- ---------------------------------------------------------------------
CREATE TABLE usuarios_estilos (
                                  id_usuario BIGINT NOT NULL REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
                                  id_estilo  BIGINT NOT NULL REFERENCES estilos(id_estilo)   ON DELETE CASCADE,
                                  PRIMARY KEY (id_usuario, id_estilo)
);

-- ---------------------------------------------------------------------
-- 4. Categorías (con su icono y color)
-- ---------------------------------------------------------------------
CREATE TABLE categorias (
                            id_categoria BIGSERIAL PRIMARY KEY,
                            nombre       VARCHAR(60)  NOT NULL UNIQUE,
                            descripcion  VARCHAR(255),
                            icono        VARCHAR(50)  NOT NULL,
                            color        VARCHAR(20)  NOT NULL
);

-- ---------------------------------------------------------------------
-- 5. Prendas
-- ---------------------------------------------------------------------
CREATE TABLE prendas (
                         id_prenda          BIGSERIAL PRIMARY KEY,
                         titulo             VARCHAR(150) NOT NULL,
                         descripcion        VARCHAR(255) NOT NULL,
                         marca              VARCHAR(100),
                         talla              VARCHAR(20)  NOT NULL,
                         estado_uso         VARCHAR(30)  NOT NULL,
                         modalidad          VARCHAR(20)  NOT NULL,
                         estado_publicacion VARCHAR(20)  NOT NULL DEFAULT 'BORRADOR',
    -- Si se intenta borrar un usuario o una categoría con prendas, no se deja (RESTRICT)
                         id_propietario     BIGINT NOT NULL REFERENCES usuarios(id_usuario)     ON DELETE RESTRICT,
                         id_categoria       BIGINT NOT NULL REFERENCES categorias(id_categoria) ON DELETE RESTRICT,
                         creado_en          TIMESTAMP NOT NULL DEFAULT NOW(),
                         actualizado_en     TIMESTAMP NOT NULL DEFAULT NOW(),
                         CONSTRAINT ck_prendas_estado_uso CHECK (estado_uso IN ('NUEVA_CON_ETIQUETA', 'COMO_NUEVA', 'BUEN_ESTADO', 'USADA')),
                         CONSTRAINT ck_prendas_modalidad  CHECK (modalidad IN ('INTERCAMBIO', 'PRESTAMO', 'AMBAS')),
                         CONSTRAINT ck_prendas_estado     CHECK (estado_publicacion IN ('BORRADOR', 'DISPONIBLE', 'RESERVADA', 'PRESTADA', 'RETIRADA'))
);

-- ---------------------------------------------------------------------
-- 6. Fotos de las prendas (solo los datos; el fichero está en disco)
-- ---------------------------------------------------------------------
CREATE TABLE fotos_prendas (
                               id_foto         BIGSERIAL PRIMARY KEY,
                               nombre_original VARCHAR(255) NOT NULL,
                               clave_disco     VARCHAR(255) NOT NULL UNIQUE,
                               tipo_mime       VARCHAR(50)  NOT NULL,
                               tamano_bytes    BIGINT       NOT NULL,
                               orden           INTEGER      NOT NULL,
    -- Si se borra la prenda, se borran sus fotos
                               id_prenda       BIGINT NOT NULL REFERENCES prendas(id_prenda) ON DELETE CASCADE,
                               subida_en       TIMESTAMP NOT NULL DEFAULT NOW(),
    -- RN-03: máximo 5 fotos; 5 MB como máximo
                               CONSTRAINT ck_fotos_orden  CHECK (orden BETWEEN 1 AND 5),
                               CONSTRAINT ck_fotos_tamano CHECK (tamano_bytes > 0 AND tamano_bytes <= 5242880),
                               CONSTRAINT ck_fotos_tipo   CHECK (tipo_mime IN ('image/jpeg', 'image/png', 'image/webp'))
);

-- ---------------------------------------------------------------------
-- 7. Solicitudes (intercambio o préstamo)
-- ---------------------------------------------------------------------
CREATE TABLE solicitudes (
                             id_solicitud              BIGSERIAL PRIMARY KEY,
                             tipo                      VARCHAR(20) NOT NULL,
                             estado                    VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
                             id_solicitante            BIGINT NOT NULL REFERENCES usuarios(id_usuario) ON DELETE RESTRICT,
                             id_prenda_solicitada      BIGINT NOT NULL REFERENCES prendas(id_prenda)   ON DELETE RESTRICT,
    -- Relación opcional (puede ser NULL): solo en intercambios
                             id_prenda_ofrecida        BIGINT REFERENCES prendas(id_prenda) ON DELETE SET NULL,
                             fecha_inicio              DATE,
                             fecha_fin                 DATE,
                             aviso_vencimiento_enviado BOOLEAN   NOT NULL DEFAULT FALSE,
                             aviso_retraso_enviado     BOOLEAN   NOT NULL DEFAULT FALSE,
                             creada_en                 TIMESTAMP NOT NULL DEFAULT NOW(),
                             actualizada_en            TIMESTAMP NOT NULL DEFAULT NOW(),
                             CONSTRAINT ck_solicitudes_tipo   CHECK (tipo IN ('INTERCAMBIO', 'PRESTAMO')),
                             CONSTRAINT ck_solicitudes_estado CHECK (estado IN ('PENDIENTE', 'ACEPTADA', 'RECHAZADA', 'CANCELADA', 'CADUCADA', 'RETRASADA', 'FINALIZADA')),
    -- RN-05: el fin del préstamo tiene que ser posterior al inicio
                             CONSTRAINT ck_solicitudes_fechas CHECK (fecha_fin IS NULL OR fecha_inicio IS NULL OR fecha_fin > fecha_inicio),
    -- RN-05: un préstamo lleva fechas; un intercambio lleva prenda ofrecida
                             CONSTRAINT ck_solicitudes_datos_tipo CHECK (
                                 (tipo = 'PRESTAMO'    AND fecha_inicio IS NOT NULL AND fecha_fin IS NOT NULL)
                                     OR (tipo = 'INTERCAMBIO' AND id_prenda_ofrecida IS NOT NULL)
                                 )
);

-- ---------------------------------------------------------------------
-- 8. Mensajes del chat de cada solicitud
-- ---------------------------------------------------------------------
CREATE TABLE mensajes (
                          id_mensaje   BIGSERIAL PRIMARY KEY,
                          contenido    VARCHAR(1000) NOT NULL,
                          id_solicitud BIGINT NOT NULL REFERENCES solicitudes(id_solicitud) ON DELETE CASCADE,
                          id_autor     BIGINT NOT NULL REFERENCES usuarios(id_usuario)      ON DELETE RESTRICT,
                          enviado_en   TIMESTAMP NOT NULL DEFAULT NOW(),
    -- RN-08: el mensaje no puede ir vacío
                          CONSTRAINT ck_mensajes_contenido CHECK (LENGTH(TRIM(contenido)) > 0)
);

-- ---------------------------------------------------------------------
-- 9. Valoraciones (reputación)
-- ---------------------------------------------------------------------
CREATE TABLE valoraciones (
                              id_valoracion BIGSERIAL PRIMARY KEY,
                              puntuacion    INTEGER NOT NULL,
                              comentario    VARCHAR(500),
                              id_solicitud  BIGINT NOT NULL REFERENCES solicitudes(id_solicitud) ON DELETE CASCADE,
                              id_evaluador  BIGINT NOT NULL REFERENCES usuarios(id_usuario)      ON DELETE RESTRICT,
                              id_evaluado   BIGINT NOT NULL REFERENCES usuarios(id_usuario)      ON DELETE RESTRICT,
                              creada_en     TIMESTAMP NOT NULL DEFAULT NOW(),
    -- RN-09: de 1 a 5 estrellas, una por persona y solicitud, y no puedes valorarte a ti mismo
                              CONSTRAINT ck_valoraciones_puntuacion CHECK (puntuacion BETWEEN 1 AND 5),
                              CONSTRAINT ck_valoraciones_distintos  CHECK (id_evaluador <> id_evaluado),
                              CONSTRAINT uq_valoraciones_una_por_persona UNIQUE (id_solicitud, id_evaluador)
);

-- ---------------------------------------------------------------------
-- 10. Notificaciones
-- ---------------------------------------------------------------------
CREATE TABLE notificaciones (
                                id_notificacion BIGSERIAL PRIMARY KEY,
                                id_destinatario BIGINT NOT NULL REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
                                tipo            VARCHAR(40)  NOT NULL,
                                mensaje         VARCHAR(300) NOT NULL,
                                recurso         VARCHAR(30)  NOT NULL,
                                recurso_id      BIGINT       NOT NULL,
                                leida           BOOLEAN      NOT NULL DEFAULT FALSE,
                                creada_en       TIMESTAMP    NOT NULL DEFAULT NOW(),
                                CONSTRAINT ck_notificaciones_tipo CHECK (tipo IN ('NUEVA_SOLICITUD', 'SOLICITUD_ACEPTADA', 'SOLICITUD_RECHAZADA',
                                                                                  'NUEVO_MENSAJE', 'PRESTAMO_VENCE_MANANA', 'PRESTAMO_RETRASADO', 'NUEVA_VALORACION'))
);

-- =====================================================================
-- ÍNDICES hechos a mano (columnas por las que se busca mucho)
-- =====================================================================

-- El catálogo siempre filtra por estado DISPONIBLE y ordena por fecha
CREATE INDEX idx_prendas_estado_fecha ON prendas (estado_publicacion, creado_en DESC);

-- "Mis prendas" y el armario de un usuario buscan por dueña
CREATE INDEX idx_prendas_propietario ON prendas (id_propietario);

-- Al aceptar, se buscan las demás solicitudes pendientes de la misma prenda
CREATE INDEX idx_solicitudes_prenda_estado ON solicitudes (id_prenda_solicitada, estado);

-- Cada usuario consulta sus notificaciones, muchas veces solo las no leídas
CREATE INDEX idx_notificaciones_destinatario_leida ON notificaciones (id_destinatario, leida);