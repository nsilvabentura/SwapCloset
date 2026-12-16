# Tareas programadas

## La tarea

Tengo una sola tarea, `revisionDiaria()`, en la clase `programador/TareasProgramadas`.
Se ejecuta todos los días a las 8 de la mañana. La hora la puse en `application.yml`
para poder cambiarla sin tocar el código:

```yaml
app:
  cron:
    diario: "0 0 8 * * *"
```

La clase de la tarea no hace nada por sí misma, solo llama a `SolicitudServicio.revisionDiaria()`,
que es donde está todo el código.

## Qué hace

1. Las solicitudes que llevan más de 7 días en PENDIENTE pasan a CADUCADA.
2. Si un préstamo se tiene que devolver mañana, le llega un aviso a quien lo tiene.
3. Si un préstamo ya tenía que estar devuelto, pasa a RETRASADA y se avisa a las dos personas.

Al terminar escribe en el log cuántas ha cambiado de cada cosa.

## Para que no mande avisos repetidos

Si la tarea se ejecuta dos veces, la segunda no hace nada nuevo:

- Solo caduca las que están PENDIENTE, así que las que ya están CADUCADA no se vuelven a tocar.
- Cuando avisa de que un préstamo vence mañana, guarda `aviso_vencimiento_enviado = true`,
  y la próxima vez solo busca las que tienen ese campo a false.
- Los préstamos retrasados solo se buscan si están ACEPTADA. Cuando pasan a RETRASADA ya no vuelven a salir.

## Cómo la he probado

Esperar a las 8 no tiene sentido, así que hice el archivo `application-dev.yml`,
que cambia el cron para que se ejecute cada minuto:

```yaml
app:
  cron:
    diario: "0 * * * * *"
```

Para usarlo, en IntelliJ voy a Edit Configurations y en Active profiles pongo `dev`.
Desde la terminal sería: `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`

En `data.sql` dejé tres solicitudes preparadas para probarla:

- La 7 está pendiente desde hace 9 días, así que tiene que caducar.
- La 5 es un préstamo que termina mañana, así que tiene que avisar a lucia_v.
- La 6 es un préstamo que terminó hace 2 días, así que tiene que pasar a retrasada.

Lo que salió en la consola:

```
Revisión diaria: 1 caducadas, 1 avisos de vencimiento, 1 retrasadas
Revisión diaria: 0 caducadas, 0 avisos de vencimiento, 0 retrasadas
```

La primera vez cambió las tres. Al minuto siguiente salió todo a 0, que quiere decir
que no repitió nada.