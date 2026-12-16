# SwapCloset · Backend

API REST para intercambiar y prestar ropa entre personas.
Proyecto Integrado Backend · 2º DAM · Nicolás Silva Bentura

## Tecnologías

- Java 21
- Spring Boot 3 (Web, Data JPA, Security, Validation)
- PostgreSQL 16 en Docker
- Lombok y MapStruct
- JWT (librería JJWT)
- Swagger (springdoc)

## Cómo arrancar el proyecto

### 1. Levantar la base de datos

Hay que tener Docker Desktop abierto. En la terminal, dentro de la carpeta del proyecto:

```
docker compose up -d
```

Esto crea un PostgreSQL 16 en el puerto **5433**:

| Dato | Valor |
|---|---|
| Base de datos | swapcloset |
| Usuario | swapcloset |
| Contraseña | swapcloset |

Las tablas y los datos de prueba se crean solos cada vez que arranca la app (`schema.sql` y `data.sql`).

### 2. Variable de entorno

La clave del JWT no está en el código. En IntelliJ hay que ir a **Edit Configurations → Environment variables** y añadir:

```
JWT_SECRET=una_clave_de_al_menos_32_caracteres
```

### 3. Ejecutar

Se ejecuta `SwapClosetApplication`. La API queda en `http://localhost:8080`.

- Swagger: http://localhost:8080/swagger-ui.html
- Postman: importar `postman/SwapCloset.postman_collection.json`

## Usuarios de prueba

Todos tienen la contraseña **password**.

| Usuario | Rol |
|---|---|
| mariana | ADMIN |
| mod_ana | MODERADOR |
| carlos99, lucia_v, pablo_r, elena_m... | USUARIO |

## Organización del código

| Carpeta | Qué hay |
|---|---|
| configuracion | Swagger y CORS (para Angular en localhost:4200) |
| controlador | Los endpoints de la API |
| dto | Lo que entra y sale en JSON |
| entidad | Las tablas como clases Java |
| excepcion | Mis excepciones y el manejador de errores |
| mapper | MapStruct: pasa de entidad a DTO y al revés |
| repositorio | Las consultas a la base de datos |
| seguridad | Login con JWT |
| servicio | Las reglas de negocio |
| almacenamiento | Guardar y leer las fotos del disco |
| programador | La tarea programada diaria |

## Endpoints principales

| Método | Ruta | Quién |
|---|---|---|
| POST | /api/v1/auth/registro | Cualquiera |
| POST | /api/v1/auth/login | Cualquiera |
| GET | /api/v1/prendas | Cualquiera (catálogo con filtros y paginación) |
| GET | /api/v1/prendas/{id} | Cualquiera |
| POST | /api/v1/prendas | USUARIO, ADMIN |
| PUT / DELETE | /api/v1/prendas/{id} | Dueño (o MOD/ADMIN para retirar) |
| POST / DELETE | /api/v1/prendas/{id}/fotos | Dueño |
| GET | /api/v1/fotos/{id} | Cualquiera |
| GET | /api/v1/categorias, /api/v1/estilos | Cualquiera |
| GET / PUT | /api/v1/usuarios/me | Logueado |
| GET | /api/v1/usuarios/afines | Logueado |
| PATCH | /api/v1/usuarios/{id}/desactivar | ADMIN, MODERADOR |
| POST | /api/v1/solicitudes | USUARIO, ADMIN |
| GET | /api/v1/solicitudes?bandeja=&estado= | Logueado |
| PATCH | /api/v1/solicitudes/{id}/estado?estado= | Según la regla |
| GET / POST | /api/v1/solicitudes/{id}/mensajes | Las dos personas de la solicitud |
| POST | /api/v1/solicitudes/{id}/valoraciones | Las dos personas de la solicitud |
| GET | /api/v1/notificaciones | Logueado |
| GET | /api/v1/informes/actividad, /ranking | ADMIN, MODERADOR |

## Consultas a la base de datos

| Tipo | Dónde | Para qué |
|---|---|---|
| Q1 · Métodos derivados | UsuarioRepositorio, SolicitudRepositorio, PrendaRepositorio... | `findByUsername`, `existsByEmailIgnoreCase`, `countBySolicitanteIdAndTipoAndEstadoIn`... |
| Q2 · JPQL con JOIN | `buscarRecibidas` | Solicitudes que me han hecho a mí |
| Q2 · JPQL con COUNT + GROUP BY | `buscarAfines` | Usuarios con estilos parecidos a los míos |
| Q2 · JPQL con COUNT + GROUP BY | `listarConContador` | Categorías con su número de prendas |
| Q2 · JPQL con AVG | `ValoracionRepositorio` | Media de valoraciones de un usuario |
| Q3 · SQL nativo | `informeActividadMensual` | Intercambios y préstamos por mes y categoría (DATE_TRUNC, TO_CHAR) |
| Q3 · SQL nativo | `rankingDelMes` | Los 5 usuarios que más publican este mes (LIMIT) |
| Q4 · @Modifying | `rechazarOtrasPendientes` | Al aceptar una solicitud, rechaza las demás de esa prenda |
| Q4 · @Modifying | `caducarPendientesAntiguas` | Caduca solicitudes de hace más de 7 días |
| Q4 · @Modifying | `cancelarPendientesDePrenda` | Al retirar una prenda, cancela sus solicitudes |
| Q5 · Proyección interfaz | `PrendaTarjetaProyeccion`, `RankingUsuarioProyeccion`, `ActividadMensualProyeccion` | Traer solo los campos que hacen falta |
| Q5 · Proyección SELECT new | `CategoriaResumenDTO` | Categoría + contador |
| Q6 · Paginación | Catálogo, mensajes, notificaciones | `Pageable` con `page`, `size` y `sort` |
| Q7 · Specification | `PrendaSpecs` | Filtros del catálogo: categoría, talla, estado, modalidad, ciudad, estilo |
| Q8 · @EntityGraph | `findConDetalleById` | Prenda con fotos, dueño y categoría en una sola consulta (evita N+1) |

## Tarea programada

`programador/TareasProgramadas` se ejecuta **todos los días a las 08:00** (`app.cron.diario` en `application.yml`) y hace tres cosas:

1. Las solicitudes **pendientes de hace más de 7 días** pasan a **CADUCADA**.
2. Los **préstamos que vencen mañana** reciben un aviso. Solo se avisa una vez.
3. Los **préstamos ya vencidos** pasan a **RETRASADA** y se avisa a las dos personas.

## Errores

Todos los errores se devuelven con el formato **ProblemDetail**:

| Código | Cuándo |
|---|---|
| 400 | Datos mal enviados (validación) |
| 401 | Sin token o token incorrecto |
| 403 | No tienes permiso |
| 404 | No existe |
| 409 | Ya existe (usuario repetido, valoración repetida...) |
| 413 | Foto de más de 5 MB |
| 415 | El archivo no es una imagen |
| 422 | Se incumple una regla de negocio |

## Decisiones que he tomado

- **Docker para la base de datos.** Así funciona igual en casa y en clase sin depender de la contraseña del PostgreSQL de cada ordenador.
- **Puerto 5433.** Para no chocar con un PostgreSQL que ya esté instalado en el 5432.
- **La clave JWT va en una variable de entorno.** Así no se sube a GitHub.
- **Fotos guardadas en disco**, en la carpeta `uploads/` (que no se sube a Git). Se descargan por `/api/v1/fotos/{id}`.
- **Primera foto = prenda publicada.** Una prenda se crea en BORRADOR y pasa a DISPONIBLE al subir la primera foto. Si se borran todas las fotos, vuelve a BORRADOR.
- **Roles sin `ROLE_`.** Se usa `hasAnyAuthority('ADMIN')`, como en clase.
- **La base se reinicia al arrancar.** `schema.sql` borra y crea las tablas, así siempre se prueba con los mismos datos.