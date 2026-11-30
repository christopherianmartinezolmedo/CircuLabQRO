# CircuLab QRO: cómo funciona y cómo se construyó

Esta guía explica, paso a paso, qué se hizo en la versión DEMO del proyecto y cómo funciona cada parte, para que cualquier integrante del equipo pueda explicarlo en la presentación o modificarlo.

---

## 1. Definición del proyecto

1. **Lectura de los lineamientos** (`Proyecto_ABD.pdf`): software funcional con base de datos propia, alineado a los ODS 9, 11, 12 o 15, con al menos 15 tablas, MER, EER, CRUD, identidad visual e informe.
2. **Elección del tema.** Se compararon dos propuestas (CircuLab QRO y Raíz Viva). Se eligió **CircuLab QRO** porque atiende tres ODS (9, 11 y 12), tiene relación directa con la industria del reciclaje y sus datos son tabulares y fáciles de cargar.
3. **Análisis de datos para justificar el problema:**
   - INEGI, Censos Económicos 2024: el 75.2 % de las unidades económicas manda sus residuos al relleno sanitario y solo el 19.6 % los entrega a empresas especializadas.
   - Data México: 1,766 unidades económicas en el subsector 562 (manejo de residuos) en mayo de 2026.
   - DENUE: la búsqueda "reciclaje Querétaro" devolvió 30 establecimientos en el estado (guardados en `datos/denue_recicladores_qro.csv`).

   **Conclusión:** hay generadores y hay recicladores, pero falta un sistema que los conecte y mida lo que se recupera.

## 2. Diseño de la base de datos

### 2.1 Entidades
Se identificaron las cosas del mundo real que el sistema necesita recordar, agrupadas en cuatro módulos:

| Módulo | Tablas |
|---|---|
| Ubicación y participantes | `municipio`, `colonia`, `participante`, `ciudadano`, `escuela`, `empresa` |
| Puntos y materiales | `punto_acopio`, `horario_punto`, `punto_material`, `categoria_material`, `tipo_material` |
| Entregas y recompensas | `entrega`, `detalle_entrega`, `recompensa`, `canje` |
| Logística | `reciclador`, `reciclador_material`, `vehiculo`, `lote`, `recoleccion` |

En total son **20 tablas**, cada una con una razón de existir (ver la sección 5 del informe).

### 2.2 Normalización
- **1FN:** una entrega con varios materiales no guarda una lista en una columna, sino una fila por material en `detalle_entrega`.
- **2FN:** en las tablas con llave compuesta (`detalle_entrega`, `reciclador_material`), los atributos dependen de la llave completa (`peso_kg` depende de la entrega **y** del material).
- **3FN:** el municipio no se repite en el participante ni en el punto, ya que se obtiene a través de la colonia.

### 2.3 Especialización (lo "extendido" del EER)
`participante` es el **supertipo** con los datos comunes (correo, colonia, puntos). Los **subtipos** `ciudadano`, `escuela` y `empresa` guardan solo lo propio (nombre y apellidos, clave CCT, RFC). La especialización es:
- **Total:** todo participante pertenece a un subtipo.
- **Disjunta (d):** nadie puede ser ciudadano y empresa a la vez.

En SQL, cada subtipo usa `participante_id` como PK y FK al mismo tiempo, con `ON DELETE CASCADE`.

### 2.4 Restricciones
- `UNIQUE`: correo, clave CCT, RFC, placas.
- `CHECK`: pesos > 0, puntos ≥ 0, día de la semana entre 1 y 7, CP de 5 dígitos, hora de cierre > hora de apertura.
- `ON DELETE RESTRICT` en catálogos: no se puede borrar un punto que tiene entregas.
- `ON DELETE CASCADE` en dependientes: al borrar una entrega se borra su detalle.

## 3. Construcción de la base de datos

| Archivo | Qué hace |
|---|---|
| `database/01_estructura.sql` | Crea la base `circulab_qro`, las 20 tablas, 3 índices y 3 vistas (`v_kg_por_material`, `v_kg_por_municipio`, `v_participante_nombre`). |
| `database/02_datos_ejemplo.sql` | Inserta los datos. Lo genera `scripts/generar_datos.py` con semilla fija (2026), así que siempre produce lo mismo. |
| `database/03_consultas.sql` | 10 consultas de ejemplo: agregaciones, JOIN de 3 y 4 tablas, `LEFT JOIN`, subconsulta con `NOT EXISTS`, `GROUP_CONCAT` y uso de vistas. |

**Datos reales:** los 18 municipios de Querétaro (claves INEGI) y los 30 recicladores del DENUE.
**Datos sintéticos:** 45 participantes, 10 puntos de acopio, 323 entregas (631 renglones de detalle), 162 lotes, 149 recolecciones y 22 canjes.

Para regenerar los datos: `python scripts/generar_datos.py`.

Los scripts se probaron en modo estricto (`ONLY_FULL_GROUP_BY`, `STRICT_TRANS_TABLES`), igual que la configuración por defecto de MySQL 8.

## 4. Diagramas

Los genera `scripts/diagramas.py` con Graphviz, **leyendo la estructura directamente de la base de datos**. Por eso el MER, el EER y el script SQL siempre coinciden.
- `docs/MER_1..4_*.pdf`: notación de Chen (entidades = rectángulos, relaciones = rombos, atributos = elipses, PK subrayada, cardinalidades 1/N/M).
- `docs/EER.pdf`: tablas con columnas, tipos, PK/FK, cardinalidades en pata de gallo y el círculo "d" de la especialización.

## 5. El programa en Java

Sigue la misma estructura que GameZone: **Maven + Swing + JDBC**, con cuatro paquetes.

```
mx.circulab
├── Main.java                    # Arranca la ventana
├── conexion/Conexion.java       # URL, usuario y contraseña de MySQL
├── conexion/PruebaConexion.java # Comprueba la conexión
├── modelo/                      # Clases de datos: Entrega, DetalleEntrega, PuntoAcopio, ...
├── dao/                         # SQL: EntregaDAO, PuntoAcopioDAO, CatalogoDAO, EstadisticaDAO
└── vista/                       # Pantallas: MainFrame, EntregasPanel, PuntosAcopioPanel, EstadisticasPanel
```

### Cómo funciona el CRUD de entregas (el más completo)
1. El usuario elige participante, punto y fecha, y agrega materiales con su peso (tabla de la derecha).
2. Al presionar **Guardar**, `EntregaDAO.insertar()` abre una **transacción** (`setAutoCommit(false)`) y:
   1. valida que el punto acepte cada material (`punto_material`);
   2. calcula los puntos: Σ(peso × `puntos_por_kg`);
   3. inserta en `entrega` y luego en `detalle_entrega`;
   4. suma los puntos al saldo del `participante`;
   5. hace `commit()`. Si algo falla, hace `rollback()` y no queda nada a medias.
3. **Actualizar** resta los puntos anteriores, reemplaza el detalle y suma los nuevos, todo en una sola transacción.
4. **Eliminar** descuenta los puntos y borra la entrega (el detalle se borra en cascada).
5. Si el participante ya canjeó los puntos, el `CHECK (puntos_acumulados >= 0)` impide dejar su saldo en negativo y la operación se revierte.

Todas las consultas usan `PreparedStatement` con parámetros (`?`), lo que evita la inyección de SQL.

### CRUD de puntos de acopio
Es un CRUD de una sola tabla con validaciones (capacidad > 0, coordenadas válidas). Si intentas borrar un punto con entregas, MySQL lo bloquea por la llave foránea y el programa lo explica (captura `14_puntos_integridad.png`).

### Estadísticas
`EstadisticaDAO` usa las vistas para obtener los indicadores, los kg por categoría y por mes (gráficas de barras dibujadas con Java2D, sin librerías extra), el acopio por municipio y el top 10 de participantes.

## 6. Evidencias

Las capturas de `docs/capturas/` se tomaron con la aplicación real conectada a la base de datos, siguiendo esta secuencia:

| Captura | Operación |
|---|---|
| 01 | Pantalla inicial |
| 02–03 | **Create**: alta de una entrega de PET y cartón, con confirmación de puntos |
| 04 | **Read**: búsqueda por participante (aparece la entrega 324) |
| 05–07 | **Update**: se agrega aluminio y los puntos se recalculan |
| 08–10 | **Delete**: confirmación y la entrega desaparece |
| 11–13 | Alta de un punto de acopio |
| 14 | Integridad referencial: no se puede borrar un punto con entregas |
| 15 | Panel de estadísticas |

## 7. Informe

`informe/informe.tex` (compilar con **XeLaTeX**) cumple el formato pedido: portada con la distribución institucional, índice, índice de tablas e índice de figuras, Times New Roman, texto en 12, títulos en 14 como máximo (solo el título va en negritas y mayúsculas), interlineado 1.15, márgenes de 2 cm, número de página abajo a la derecha y referencias en APA 7.

> Si compilas en tu computadora con Windows, se usará Times New Roman. En entornos sin esa fuente (como Linux), el documento usa TeX Gyre Termes, que tiene el mismo diseño.

## 8. Ideas para la presentación
1. Abrir con el dato del INEGI: el 75.2 % de los residuos va al relleno sanitario.
2. Mostrar el EER y explicar la especialización de participante.
3. Hacer el CRUD en vivo: registrar una entrega y ver cómo suben los puntos y las estadísticas.
4. Intentar borrar un punto con entregas para mostrar la integridad referencial.
5. Cerrar con el impacto en los ODS 9, 11 y 12.
