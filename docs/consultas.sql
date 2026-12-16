-- =====================================================================
-- SwapCloset · Consultas SQL de ejemplo
-- Responden a preguntas del cliente. Son la base de las consultas
-- nativas que luego están en los repositorios.
-- =====================================================================


-- ---------------------------------------------------------------------
-- Pregunta 1: ¿Cuántos intercambios y préstamos se piden cada mes
--             en cada categoría?
-- Se usa en: SolicitudRepositorio.informeActividadMensual
--            GET /api/v1/informes/actividad
-- ---------------------------------------------------------------------
SELECT TO_CHAR(DATE_TRUNC('month', s.creada_en), 'YYYY-MM') AS mes,
       c.nombre AS categoria,
       COUNT(CASE WHEN s.tipo = 'INTERCAMBIO' THEN 1 END) AS intercambios,
       COUNT(CASE WHEN s.tipo = 'PRESTAMO' THEN 1 END) AS prestamos
FROM solicitudes s
         JOIN prendas p ON p.id_prenda = s.id_prenda_solicitada
         JOIN categorias c ON c.id_categoria = p.id_categoria
GROUP BY mes, c.nombre
ORDER BY mes DESC, c.nombre;


-- ---------------------------------------------------------------------
-- Pregunta 2: ¿Quiénes son las 5 personas que más prendas han
--             publicado este mes?
-- Se usa en: UsuarioRepositorio.rankingDelMes
--            GET /api/v1/informes/ranking
-- ---------------------------------------------------------------------
SELECT u.username AS username,
       COUNT(p.id_prenda) AS publicaciones
FROM usuarios u
         LEFT JOIN prendas p ON p.id_propietario = u.id_usuario
    AND p.creado_en >= DATE_TRUNC('month', CURRENT_DATE)
WHERE u.activo = TRUE
GROUP BY u.username
ORDER BY publicaciones DESC
    LIMIT 5;


-- ---------------------------------------------------------------------
-- Pregunta 3: ¿Qué reputación tiene cada persona?
--             (media de estrellas con un decimal y número de valoraciones)
-- Se usa en: ValoracionRepositorio (media con AVG) y countByEvaluadoId
--            GET /api/v1/usuarios/{id}
-- ---------------------------------------------------------------------
SELECT u.username AS username,
       ROUND(COALESCE(AVG(v.puntuacion), 0), 1) AS media,
       COUNT(v.id_valoracion) AS total_valoraciones
FROM usuarios u
         LEFT JOIN valoraciones v ON v.id_evaluado = u.id_usuario
GROUP BY u.username
ORDER BY media DESC, total_valoraciones DESC;