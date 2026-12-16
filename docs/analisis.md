# Análisis de SwapCloset

## La idea

SwapCloset es una app para cambiar o prestar ropa. Cada persona sube sus prendas con fotos
y otras personas le piden un intercambio o un préstamo. Mientras tanto hablan por un chat
y, cuando terminan, se valoran entre ellas.

Para sacar las entidades subrayé los sustantivos del enunciado (usuario, prenda, foto,
solicitud...), los verbos para las operaciones (publicar, solicitar, aceptar...) y las
condiciones para las reglas de negocio.

## Entidades

**Usuario** (`usuarios`): id, username y email (los dos únicos), password cifrada,
nombre, apellidos, ciudad, fecha de nacimiento, biografía, tallas (camiseta, pantalón
y calzado), rol (USUARIO, MODERADOR o ADMIN), activo y las fechas de creado y actualizado.

**Estilo** (`estilos`): id, nombre (único) y descripción. Por ejemplo casual o vintage.

**Categoria** (`categorias`): id, nombre (único), descripción, icono y color.

**Prenda** (`prendas`): id, título, descripción, marca, talla, estado de uso
(NUEVA_CON_ETIQUETA, COMO_NUEVA, BUEN_ESTADO, USADA), modalidad (INTERCAMBIO, PRESTAMO
o AMBAS), estado de publicación (BORRADOR, DISPONIBLE, RESERVADA, PRESTADA, RETIRADA),
dueño, categoría y fechas.

**FotoPrenda** (`fotos_prendas`): id, nombre original, nombre en disco, tipo (jpg, png
o webp), tamaño, orden (de 1 a 5), la prenda a la que pertenece y cuándo se subió.
La imagen no se guarda en la base de datos, solo estos datos. El archivo va en `uploads/`.

**Solicitud** (`solicitudes`): id, tipo (INTERCAMBIO o PRESTAMO), estado, quién la pide,
la prenda que pide, la prenda que ofrece (solo en intercambios), las fechas de inicio y fin
(solo en préstamos), dos campos para saber si ya se avisó del vencimiento o del retraso
y las fechas.

**Mensaje** (`mensajes`): id, texto, solicitud, autor y fecha.

**Valoracion** (`valoraciones`): id, puntuación (de 1 a 5), comentario, solicitud,
quién valora, a quién valora y fecha.

**Notificacion** (`notificaciones`): id, destinatario, tipo, texto, a qué se refiere
(por ejemplo SOLICITUD 5), si está leída y fecha.

## Relaciones

- Usuario – Prenda: **1:N**. Un usuario tiene muchas prendas y cada prenda tiene un dueño.
- Categoria – Prenda: **1:N**.
- Prenda – FotoPrenda: **1:N**. De 0 a 5 fotos por prenda.
- Usuario – Estilo: **N:M**. Un usuario tiene varios estilos y un estilo lo tienen muchos
  usuarios, así que necesita la tabla intermedia `usuarios_estilos`.
- Usuario – Solicitud: **1:N**. Una persona puede hacer muchas solicitudes.
- Prenda – Solicitud: **1:N**. Una prenda puede recibir muchas solicitudes.
- Prenda ofrecida – Solicitud: **1:N opcional**. Solo se rellena en los intercambios,
  por eso `id_prenda_ofrecida` puede ser NULL.
- Solicitud – Mensaje: **1:N**. Cada solicitud tiene su chat.
- Solicitud – Valoracion: **1:N**. Como mucho 2 valoraciones, una por cada persona.
- Usuario – Notificacion: **1:N**.

El diagrama está en `diagrama-er.png`.

## Qué pasa al borrar

- Si se borra una prenda, se borran sus fotos (CASCADE).
- Si se borra una solicitud, se borran sus mensajes y valoraciones (CASCADE).
- No se puede borrar un usuario o una categoría que tenga prendas (RESTRICT).
- Si se borra la prenda ofrecida, la solicitud se queda con ese campo a NULL (SET NULL).

De todas formas, en la app casi no se borra nada. Las prendas se retiran
(estado RETIRADA) y los usuarios se desactivan (`activo = false`).

## Reglas de negocio que afectan a los datos

- **RN-01:** solo se registran mayores de 16 años. Lo compruebo con mi validador `@EdadMinima`.
  Si el username o el email ya existen, devuelvo 409.
- **RN-02:** de 1 a 5 estilos por persona. Tallas: camiseta de XS a XXL, pantalón de 34 a 50
  y calzado de 35 a 46. Hay un CHECK en la tabla y validaciones en el DTO.
- **RN-03:** una prenda sin fotos se queda en BORRADOR. Con la primera foto pasa a DISPONIBLE.
  Como máximo 5 fotos.
- **RN-04:** no puedes pedir una prenda tuya, una que no esté DISPONIBLE o una que no admita
  ese tipo de solicitud, y tampoco tener dos solicitudes pendientes de la misma prenda.
- **RN-05:** en un intercambio ofreces una prenda tuya DISPONIBLE. Un préstamo empieza hoy
  o más tarde, dura 30 días como máximo y solo puedes tener 3 préstamos activos.
- **RN-06:** solo se permiten algunos cambios de estado (por ejemplo, PENDIENTE a ACEPTADA).
  Cualquier otro da 422.
- **RN-07:** al aceptar, la prenda pasa a RESERVADA o PRESTADA y las demás solicitudes
  pendientes de esa prenda se rechazan. Al terminar un intercambio, las prendas cambian de dueño.
- **RN-08:** en el chat solo escriben las dos personas de la solicitud, con mensajes de 1 a 1000
  caracteres. No se puede escribir si la solicitud está rechazada, cancelada o caducada.
- **RN-09:** se valora de 1 a 5, solo una vez por persona y solo cuando la solicitud está
  FINALIZADA. En la tabla hay un UNIQUE de solicitud + evaluador.
- **RN-10:** una prenda retirada no sale en el catálogo y sus solicitudes pendientes se cancelan.

## Normalización

Creo que está en 3FN porque cada tabla guarda una sola cosa y no repito datos.
Por ejemplo, los estilos no los guardo como texto dentro de usuarios, sino en su tabla
y unidos con `usuarios_estilos`.

La media de las valoraciones no la guardo: la calculo con `AVG` cada vez que se pide un
perfil. Así nunca se queda desactualizada.