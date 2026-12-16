# SwapCloset · Backend

API REST para cambiar y prestar ropa entre personas.
Proyecto Integrado de Backend de 2º DAM, hecho por Nicolás Silva Bentura.

Está hecho con Java 21, Spring Boot 3, PostgreSQL 16 (en Docker), JPA, Lombok, MapStruct,
Spring Security con JWT y Swagger.

## Cómo arrancarlo

**1. Base de datos.** Con Docker Desktop abierto, en la carpeta del proyecto:

```
docker compose up -d
```

Se crea un PostgreSQL en el puerto **5433** (base `swapcloset`, usuario `swapcloset`,
contraseña `swapcloset`). Uso el 5433 para que no choque si ya hay otro PostgreSQL instalado.
Las tablas y los datos se cargan solos al arrancar la app con `schema.sql` y `data.sql`.

**2. Variable de entorno.** La clave del JWT no está en el código para no subirla a GitHub.
Hay que crear la variable `JWT_SECRET` con una clave de al menos 32 caracteres:

- En IntelliJ: Edit Configurations → Environment variables → `JWT_SECRET=...`
- En la terminal (PowerShell): `$env:JWT_SECRET="tu_clave_de_32_caracteres_o_mas"`

**3. Arrancar.**

```
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080`.
- Swagger: http://localhost:8080/swagger-ui.html
- Postman: importar `postman/SwapCloset.postman_collection.json`

## Usuarios de prueba

La contraseña de todos es **password**.

- `mariana` → ADMIN
- `mod_ana` → MODERADOR
- `carlos99`, `lucia_v`, `pablo_r`, `elena_m`, `javi_s`, `sofia_d`, `diego_t`, `clara_f` → USUARIO

## Diagrama E/R

![Diagrama E/R](docs/diagrama-er.png)

El análisis completo (entidades, relaciones y reglas) está en `docs/analisis.md`.

## Consultas

| Tipo | Repositorio | Método | La usa |
|---|---|---|---|
| Q1 derivada | UsuarioRepositorio | `findByUsername` | Login y filtro JWT |
| Q1 derivada | UsuarioRepositorio | `existsByUsernameIgnoreCase`, `existsByEmailIgnoreCase` | POST /auth/registro |
| Q1 derivada | SolicitudRepositorio | `existsBySolicitanteIdAndPrendaSolicitadaIdAndEstado` | POST /solicitudes |
| Q1 derivada | SolicitudRepositorio | `countBySolicitanteIdAndTipoAndEstadoIn` | POST /solicitudes (máximo 3 préstamos) |
| Q1 derivada | SolicitudRepositorio | `findBySolicitanteIdOrderByCreadaEnDesc` | GET /solicitudes?bandeja=enviadas |
| Q1 derivada | SolicitudRepositorio | `findByTipoAndEstadoAndFechaFin...`, `findByTipoAndEstadoAndFechaFinBefore` | Tarea diaria |
| Q1 derivada | ValoracionRepositorio | `existsBySolicitudIdAndEvaluadorId` | POST /solicitudes/{id}/valoraciones |
| Q2 JPQL JOIN | SolicitudRepositorio | `buscarRecibidas` | GET /solicitudes?bandeja=recibidas |
| Q2 JPQL GROUP BY | UsuarioRepositorio | `buscarAfines` | GET /usuarios/afines |
| Q2 JPQL GROUP BY | CategoriaRepositorio | `listarConContador` | GET /categorias |
| Q2 JPQL AVG | ValoracionRepositorio | `obtenerMedia` | GET /usuarios/{id} y /usuarios/me |
| Q3 nativa | SolicitudRepositorio | `informeActividadMensual` | GET /informes/actividad |
| Q3 nativa | UsuarioRepositorio | `rankingDelMes` | GET /informes/ranking |
| Q4 @Modifying | SolicitudRepositorio | `rechazarOtrasPendientes` | PATCH /solicitudes/{id}/estado (aceptar) |
| Q4 @Modifying | SolicitudRepositorio | `cancelarPendientesDePrenda` | DELETE /prendas/{id} |
| Q4 @Modifying | SolicitudRepositorio | `caducarPendientesAntiguas` | Tarea diaria |
| Q5 proyección interfaz | PrendaRepositorio | `findByPropietarioIdAndEstadoPublicacionNot` | GET /usuarios/{id}/prendas |
| Q5 proyección interfaz | PrendaRepositorio | `findByPropietarioIdAndEstadoPublicacion` | GET /usuarios/me/prendas-disponibles |
| Q5 SELECT new | CategoriaRepositorio | `listarConContador` (CategoriaResumenDTO) | GET /categorias |
| Q6 paginación | MensajeRepositorio | `findBySolicitudIdOrderByEnviadoEnAsc` | GET /solicitudes/{id}/mensajes |
| Q6 paginación | NotificacionRepositorio | `findByDestinatarioId...` | GET /notificaciones?leida= |
| Q7 Specification | PrendaRepositorio + PrendaSpecs | `findAll(filtros, paginacion)` | GET /prendas (catálogo con filtros) |
| Q8 @EntityGraph | PrendaRepositorio | `findConDetalleById` | GET /prendas/{id} |

Las consultas en SQL normal (las que usé de base para las nativas) están en `docs/consultas.sql`.

## Tarea programada

Todos los días a las 8:00 se ejecuta una revisión que:
1. caduca las solicitudes que llevan más de 7 días pendientes,
2. avisa de los préstamos que vencen mañana,
3. marca como retrasados los préstamos que ya han vencido y avisa a las dos personas.

Para probarla hay un perfil `dev` que la ejecuta cada minuto. Lo explico en `docs/tareas.md`.

## Decisiones que he tomado

- **Docker para la base de datos**, para que funcione igual en casa y en clase.
- **Las fotos se guardan en disco** (carpeta `uploads/`, que no se sube a Git). En la base
  de datos solo guardo su nombre, tipo y tamaño. Se descargan con `GET /api/v1/fotos/{id}`.
- **Una prenda nueva está en BORRADOR** y pasa sola a DISPONIBLE al subir la primera foto.
  Si se borran todas las fotos, vuelve a BORRADOR.
- **Las prendas no se borran, se retiran** (estado RETIRADA), y los usuarios se desactivan.
  Así no se pierde el historial de solicitudes.
- **Los roles no llevan `ROLE_`** y uso `hasAnyAuthority`, como en clase.
- **La base se reinicia cada vez que arranca la app**, porque `schema.sql` borra y crea
  las tablas. Así siempre pruebo con los mismos datos.
- **No he desnormalizado nada.** La reputación (media de estrellas) no la guardo,
  la calculo con `AVG` cada vez.
- **Los errores salen con ProblemDetail**: 400 validación, 401 sin login, 403 sin permiso,
  404 no existe, 409 repetido, 413 foto demasiado grande, 415 no es una imagen
  y 422 regla de negocio.