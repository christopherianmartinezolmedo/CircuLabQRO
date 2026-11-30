-- =====================================================================
--  CircuLab QRO - Script 03: consultas SQL de ejemplo
-- =====================================================================
SET NAMES utf8mb4;
USE circulab_qro;

-- 1. Kilogramos recuperados por categoría de material (agregación + JOIN)
SELECT cm.nombre AS categoria,
       ROUND(SUM(de.peso_kg), 2) AS total_kg
FROM detalle_entrega de
JOIN tipo_material tm      ON tm.material_id  = de.material_id
JOIN categoria_material cm ON cm.categoria_id = tm.categoria_id
GROUP BY cm.nombre
ORDER BY total_kg DESC;

-- 2. Evolución mensual del acopio en 2026
SELECT MONTH(e.fecha_entrega)       AS mes,
       COUNT(DISTINCT e.entrega_id) AS entregas,
       ROUND(SUM(de.peso_kg), 2)    AS total_kg
FROM entrega e
JOIN detalle_entrega de ON de.entrega_id = e.entrega_id
WHERE YEAR(e.fecha_entrega) = 2026
GROUP BY MONTH(e.fecha_entrega)
ORDER BY mes;

-- 3. Los 10 participantes con mayor aportación (usa la vista v_participante_nombre)
SELECT vp.nombre, vp.tipo_participante,
       ROUND(SUM(de.peso_kg), 2) AS total_kg,
       vp.puntos_acumulados
FROM v_participante_nombre vp
JOIN entrega e          ON e.participante_id = vp.participante_id
JOIN detalle_entrega de ON de.entrega_id    = e.entrega_id
GROUP BY vp.participante_id, vp.nombre, vp.tipo_participante, vp.puntos_acumulados
ORDER BY total_kg DESC
LIMIT 10;

-- 4. Aportación por tipo de participante (especialización del EER)
SELECT p.tipo_participante,
       COUNT(DISTINCT p.participante_id) AS participantes,
       ROUND(SUM(de.peso_kg), 2)         AS total_kg,
       ROUND(SUM(de.peso_kg) / COUNT(DISTINCT p.participante_id), 2) AS kg_por_participante
FROM participante p
JOIN entrega e          ON e.participante_id = p.participante_id
JOIN detalle_entrega de ON de.entrega_id    = e.entrega_id
GROUP BY p.tipo_participante;

-- 5. Ocupación de cada punto de acopio: material en lotes abiertos frente a su capacidad
SELECT pa.nombre, pa.tipo_punto, pa.capacidad_kg,
       COALESCE(SUM(l.peso_total_kg), 0) AS kg_en_lotes_abiertos,
       ROUND(COALESCE(SUM(l.peso_total_kg), 0) / pa.capacidad_kg * 100, 1) AS porcentaje_ocupacion
FROM punto_acopio pa
LEFT JOIN lote l ON l.punto_id = pa.punto_id AND l.estado = 'ABIERTO'
GROUP BY pa.punto_id, pa.nombre, pa.tipo_punto, pa.capacidad_kg
ORDER BY porcentaje_ocupacion DESC;

-- 6. Recicladores del DENUE que compran PET, ordenados por precio ofrecido
SELECT r.nombre AS reciclador, m.nombre AS municipio, rm.precio_kg
FROM reciclador r
JOIN municipio m            ON m.municipio_id  = r.municipio_id
JOIN reciclador_material rm ON rm.reciclador_id = r.reciclador_id
JOIN tipo_material tm       ON tm.material_id  = rm.material_id
WHERE tm.nombre = 'PET'
ORDER BY rm.precio_kg DESC;

-- 7. Lotes cerrados pendientes de recolección (subconsulta con NOT EXISTS)
SELECT l.lote_id, pa.nombre AS punto, tm.nombre AS material, l.peso_total_kg, l.fecha_cierre
FROM lote l
JOIN punto_acopio pa  ON pa.punto_id    = l.punto_id
JOIN tipo_material tm ON tm.material_id = l.material_id
WHERE l.estado = 'CERRADO'
  AND NOT EXISTS (SELECT 1 FROM recoleccion r
                  WHERE r.lote_id = l.lote_id AND r.estado = 'REALIZADA');

-- 8. Diferencia entre el peso del lote y el peso recibido por el reciclador (merma)
SELECT r.recoleccion_id, rc.nombre AS reciclador, l.peso_total_kg, r.peso_recibido_kg,
       ROUND(l.peso_total_kg - r.peso_recibido_kg, 2) AS merma_kg
FROM recoleccion r
JOIN lote l        ON l.lote_id        = r.lote_id
JOIN reciclador rc ON rc.reciclador_id = r.reciclador_id
WHERE r.estado = 'REALIZADA'
ORDER BY merma_kg DESC
LIMIT 10;

-- 9. Puntos de acopio abiertos los sábados y los materiales que aceptan
SELECT pa.nombre, h.hora_apertura, h.hora_cierre,
       GROUP_CONCAT(tm.nombre ORDER BY tm.nombre SEPARATOR ', ') AS materiales
FROM punto_acopio pa
JOIN horario_punto h   ON h.punto_id     = pa.punto_id AND h.dia_semana = 6
JOIN punto_material pm ON pm.punto_id    = pa.punto_id
JOIN tipo_material tm  ON tm.material_id = pm.material_id
GROUP BY pa.punto_id, pa.nombre, h.hora_apertura, h.hora_cierre;

-- 10. Recompensas más canjeadas
SELECT rc.nombre, COUNT(c.canje_id) AS canjes, SUM(c.puntos_usados) AS puntos_usados
FROM recompensa rc
LEFT JOIN canje c ON c.recompensa_id = rc.recompensa_id
GROUP BY rc.recompensa_id, rc.nombre
ORDER BY canjes DESC;
