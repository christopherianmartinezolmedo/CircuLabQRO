# Guía paso a paso de CircuLab QRO

Esta guía explica **dónde está cada cosa, cómo abrirla, qué se hizo y cómo se hizo**, y trae el **guion para presentar**. Está escrita para que cualquiera de los dos integrantes pueda correr el proyecto y explicarlo.

> El proyecto completo está en tu escritorio, en `C:\Users\Chris\Desktop\CircuLabQRO`, y en GitHub: <https://github.com/christopherianmartinezolmedo/CircuLabQRO>

---

## 1. Mapa del proyecto: qué es cada cosa y cómo abrirla

| Qué quieres ver | Dónde está | Cómo abrirlo |
|---|---|---|
| **Informe final** (lo que se entrega) | `informe/informe.pdf` | Doble clic (cualquier visor de PDF). |
| **Presentación** | En línea: <https://claude.ai/artifact/C3DN1skN4xgTYv6hJmHA3s> · Respaldo sin internet: `presentacion/CircuLabQRO_Presentacion.pdf` | El enlace se abre en el navegador; tiene modo **Present** y notas del orador. Desde ahí también puedes exportarla a PowerPoint o PDF. |
| **MER en PDF** (entrega PADB) | `PADB/MER_CircuLabQRO.pdf` | Doble clic. El diagrama es vectorial: haz zoom. |
| **Script de la base de datos** | `database/01_estructura.sql` (estructura) y `database/02_datos_ejemplo.sql` (datos) | MySQL Workbench → *File > Open SQL Script* (ver sección 3). |
| **Consultas SQL de ejemplo** | `database/03_consultas.sql` | MySQL Workbench. |
| **Programa con el CRUD** | `src/main/java/mx/circulab/…` (proyecto Maven) | IntelliJ IDEA (ver sección 4). |
| **Análisis de datos (para ver)** | `analisis/analisis_circulab.html` | Doble clic: se abre en el navegador con todas las gráficas. No requiere instalar nada. |
| **Análisis de datos (para ejecutar)** | `analisis/analisis_circulab.ipynb` | Jupyter Notebook (Anaconda) o VS Code (ver sección 6). |
| Gráficas del análisis | `analisis/graficas/*.png` | Cualquier visor de imágenes. |
| Diagramas MER / EER sueltos | `docs/MER_completo.pdf`, `docs/EER.pdf`, `docs/MER_1..4_*.pdf` | Visor de PDF. |
| Capturas del CRUD funcionando | `docs/capturas/` (28 imágenes) | Visor de imágenes. |
| Logo, isotipo y paleta | `identidad/` | `logo.png`; la paleta está en `paleta.md`. |
| Datos reales del DENUE | `datos/denue_recicladores_qro.csv` | Excel. |
| Esta guía | `GUIA_CircuLabQRO.html` (raíz del proyecto) | Doble clic, se abre en el navegador. |

### ¿Dónde está cada requisito del PDF del proyecto?

| Requisito | Dónde se cumple |
|---|---|
| Problema real y ODS 9, 11, 12 | Informe §3 · Análisis de datos, parte 1 · Diapositivas 2–4 |
| Datasets analizados | INEGI (Censos Económicos 2024), Data México, DENUE (`datos/`) · Informe §3 y §9 |
| Objetivo alineado a la industria y a los ODS | Informe §3.2–3.4 |
| Base de datos con ≥15 tablas y normalización | 20 tablas en `database/01_estructura.sql` · Informe §5 |
| MER y EER | Informe §5.3–5.4 · `PADB/MER_CircuLabQRO.pdf` · `docs/EER.pdf` |
| Prototipo con al menos un CRUD | 3 CRUD completos + módulo de canjes · `src/` · Informe §6 |
| Identidad: nombre, logo, slogan, colores | `identidad/` · Informe §2 · Diapositiva 5 |
| Estadísticas (opcional) | Pestaña Estadísticas · Informe §8 · Análisis de datos |
| Viabilidad técnica, económica y social | Informe §10 · Diapositiva 18 |
| Historias de usuario | Informe §4 (10 historias) · Diapositiva 6 |
| Ejemplos de consultas SQL | `database/03_consultas.sql` · Informe §7 |
| Evidencias del CRUD | `docs/capturas/` · Informe §6.2 |
| Impacto en la industria y los ODS | Informe §11 · Diapositiva 19 |
| Script de creación y datos de ejemplo | `database/01_estructura.sql` y `database/02_datos_ejemplo.sql` |
| Presentación final | Enlace de arriba + `presentacion/` |

---

## 2. Lo que necesitas instalado

| Programa | Para qué | ¿Ya lo tienes? |
|---|---|---|
| **MySQL Server 8** y **MySQL Workbench** | La base de datos | Sí, lo usaste con GameZone. |
| **IntelliJ IDEA** | Correr el programa en Java | Sí. |
| **JDK 17 o superior** | Compilar Java | IntelliJ lo descarga si falta (*File > Project Structure > SDK > Download JDK*). |
| **Anaconda** (Jupyter) | Ejecutar el análisis de datos | Sí, tienes Anaconda. Solo hace falta para *ejecutar* el notebook; para *verlo* basta el `.html`. |

---

## 3. Paso 1: crear la base de datos en MySQL Workbench

1. Abre **MySQL Workbench** y entra a tu conexión local (normalmente *Local instance MySQL80*) con tu contraseña.
2. Menú **File > Open SQL Script…** y elige `database/01_estructura.sql`.
3. Presiona el **rayo ⚡** (*Execute*). Debe terminar sin errores en la pestaña *Output*.
   - Crea la base `circulab_qro` con 20 tablas, 3 vistas y 3 índices.
   - Ojo: empieza con `DROP DATABASE IF EXISTS circulab_qro`. Si ya existía, la borra y la crea de nuevo.
4. Abre `database/02_datos_ejemplo.sql` y ejecútalo igual con el **rayo ⚡**. Carga los datos de ejemplo (30 recicladores reales del DENUE, 45 participantes, 323 entregas…).
5. En el panel izquierdo (*Schemas*), da clic derecho → **Refresh All**. Verás `circulab_qro` con sus tablas.
6. (Opcional) Abre `database/03_consultas.sql` y ejecútalo para ver los resultados de las 10 consultas de ejemplo.

**Para ver el EER dentro de Workbench:** menú **Database > Reverse Engineer…**, elige la conexión, selecciona `circulab_qro` y continúa con *Next*. Workbench dibuja el diagrama con todas las tablas y relaciones.

> **Para reiniciar la demo** (dejar los datos como al inicio), vuelve a ejecutar `01_estructura.sql` y luego `02_datos_ejemplo.sql`.

---

## 4. Paso 2: abrir y ejecutar el programa en IntelliJ

1. Abre **IntelliJ IDEA** → **File > Open…** → selecciona la carpeta `CircuLabQRO` (la que tiene `pom.xml`) → **Open**.
2. Si pregunta, elige **Trust Project** y **Load as Maven project**. Espera a que termine de descargar las dependencias (barra de progreso abajo a la derecha). Descarga solo el conector `mysql-connector-j 9.2.0`.
3. Pon tu contraseña de MySQL: abre `src/main/java/mx/circulab/conexion/Conexion.java` y cambia la última línea de datos:
   ```java
   private static final String PASSWORD = System.getProperty("circulab.password", "TU_CONTRASEÑA");
   ```
   (Cambia `""` por tu contraseña. Si tu usuario no es `root`, cámbialo en `USUARIO`.)
   > No subas tu contraseña a GitHub. Otra opción, sin tocar el código: *Run > Edit Configurations > VM options* → `-Dcirculab.password=TU_CONTRASEÑA`.
4. **Prueba la conexión:** abre `conexion/PruebaConexion.java` y presiona el **▶ verde** junto a `main`. Debe imprimir `Conexión exitosa a: circulab_qro (MySQL 8…)`.
5. **Ejecuta la aplicación:** abre `src/main/java/mx/circulab/Main.java` y presiona el **▶ verde**. Se abre la ventana de CircuLab QRO.

### Si algo falla

| Mensaje | Causa y solución |
|---|---|
| `Access denied for user 'root'@'localhost'` | La contraseña en `Conexion.java` no es la de tu MySQL. |
| `Communications link failure` | MySQL no está encendido. Windows: busca **Servicios** → **MySQL80** → *Iniciar*. |
| `Unknown database 'circulab_qro'` | Falta ejecutar `01_estructura.sql` (Paso 1). |
| `Public Key Retrieval is not allowed` | Ya está resuelto en la URL (`allowPublicKeyRetrieval=true`); revisa que no la hayas cambiado. |
| Las clases salen en rojo / no encuentra `java.sql` | *File > Project Structure > Project > SDK*: elige JDK 17 o superior. Luego clic derecho en `pom.xml` → *Maven > Reload project*. |
| Acentos raros en los datos | Ejecutaste los scripts con otra codificación. Vuelve a correrlos desde Workbench (ya traen `SET NAMES utf8mb4`). |

---

## 5. Paso 3: probar el CRUD (qué hacer en cada pestaña)

La ventana tiene cinco pestañas. Así se prueba cada una:

### Entregas (CRUD completo)
- **Crear:** elige participante, punto de acopio y fecha; en *Materiales entregados* elige un material, escribe el peso y presiona **+ Agregar** (repite para varios materiales). Presiona **Guardar**: aparece cuántos puntos ganó el participante.
- **Leer:** escribe un nombre en *Buscar por participante o punto* → **Buscar**.
- **Actualizar:** da clic en una fila de la tabla (se llena el formulario), cambia o agrega materiales → **Actualizar**. Los puntos se recalculan.
- **Eliminar:** selecciona una fila → **Eliminar** → *Sí*. Se descuentan los puntos.
- Prueba la validación: elige un material que el punto no acepte (por ejemplo, *Fierro y chatarra* en el *Punto Limpio Carretas*) y el sistema lo rechaza.

### Participantes (CRUD completo, especialización del EER)
- Cambia el **Tipo de participante** (Ciudadano / Escuela / Empresa): el panel derecho cambia y pide los datos de ese subtipo.
- **Guardar** crea el registro en `participante` y en `ciudadano`, `escuela` o `empresa`, en una sola transacción.
- **Eliminar** a alguien con entregas está bloqueado por la llave foránea: el programa te sugiere desmarcar *Activo*.
- Prueba con un RFC o una clave CCT repetidos: la base los rechaza por `UNIQUE`.

### Puntos de acopio (CRUD completo)
- Alta, edición y baja de puntos fijos y móviles. No deja borrar un punto con entregas (integridad referencial).

### Canjes
- Elige un participante (se ve su saldo) y una recompensa (se ve su costo y stock) → **Registrar canje**.
- Si el saldo no alcanza, lo rechaza. **Cancelar canje seleccionado** devuelve los puntos y la pieza al stock.

### Estadísticas
- Indicadores, kilogramos por categoría y por mes, acopio por municipio y top 10. Se actualizan al registrar entregas o al presionar **Actualizar estadísticas**.

Puedes revisar en Workbench lo que hizo el programa, por ejemplo:
```sql
SELECT * FROM v_participante_nombre ORDER BY participante_id DESC;
SELECT * FROM entrega ORDER BY entrega_id DESC LIMIT 5;
```

---

## 6. Paso 4: el análisis de datos

**Solo verlo:** abre `analisis/analisis_circulab.html` con doble clic. Ya trae todas las gráficas y resultados.

**Ejecutarlo tú mismo (Jupyter):**
1. Abre **Anaconda Navigator** → **Jupyter Notebook** (o, desde *Anaconda Prompt*, escribe `jupyter notebook`).
2. En la pestaña del navegador, entra a la carpeta `CircuLabQRO/analisis` y abre `analisis_circulab.ipynb`.
3. La primera vez instala los conectores. En *Anaconda Prompt*:
   ```
   pip install sqlalchemy pymysql
   ```
4. En la segunda celda, cambia `PASSWORD = ""` por tu contraseña de MySQL.
5. Menú **Run > Run All Cells** (o *Cell > Run All*).
   - Si hay conexión a MySQL, usa la base en vivo (dice `Datos cargados desde: MySQL`).
   - Si no, usa los CSV de `analisis/datos/` (una copia de la base), así que **siempre funciona**.

Qué contiene: la parte 1 dimensiona el problema con datos oficiales (INEGI y DENUE); la parte 2 analiza la operación (materiales, tendencia mensual, municipios, tipo de participante, Pareto, merma y canjes) y cierra con recomendaciones.

---

## 7. Qué se hizo y cómo (paso a paso)

### 7.1 Definición del proyecto
1. Se leyeron los lineamientos (`Proyecto_ABD.pdf`) y se compararon dos propuestas (CircuLab QRO y Raíz Viva). Se eligió **CircuLab QRO** por cubrir tres ODS (9, 11 y 12), por su vínculo directo con la industria del reciclaje y porque sus datos son tabulares.
2. **Análisis de datos para justificar el problema:**
   - INEGI, Censos Económicos 2024: el 75.2 % de las unidades económicas manda sus residuos al relleno sanitario y solo el 19.6 % los entrega a empresas especializadas.
   - Data México: 1,766 unidades económicas en el subsector 562 (manejo de residuos).
   - DENUE: con la búsqueda «reciclaje Querétaro» se encontraron 30 recicladores en el estado (`datos/denue_recicladores_qro.csv`).

### 7.2 Diseño de la base de datos
- **Entidades:** se partió de los procesos del software (registrar participantes, administrar puntos, registrar entregas, logística, canjes y estadísticas). De ahí salieron **20 tablas**, agrupadas en ubicación, participantes, puntos y materiales, operación e incentivos, y logística.
- **Normalización:**
  - **1FN:** una entrega con varios materiales se guarda como una fila por material en `detalle_entrega`, no como una lista.
  - **2FN:** en `detalle_entrega` el peso depende de la entrega *y* del material.
  - **3FN:** el municipio no se repite en participantes ni puntos, porque se obtiene a través de la colonia.
- **Especialización (EER):** `participante` → `ciudadano` | `escuela` | `empresa`. Es total y disjunta, con una tabla por subtipo que comparte la llave (PK y FK).
- **Restricciones:** `UNIQUE` (correo, CCT, RFC, placas), `CHECK` (pesos > 0, puntos ≥ 0, CP de 5 dígitos, horarios válidos), `ENUM` y acciones referenciales (`CASCADE`, `RESTRICT`, `SET NULL`).

### 7.3 Construcción de la base
- `01_estructura.sql` crea todo; `02_datos_ejemplo.sql` lo genera `scripts/generar_datos.py` con semilla fija (siempre produce los mismos datos).
- Los scripts se probaron en el **modo estricto de MySQL 8** (`ONLY_FULL_GROUP_BY`, `STRICT_TRANS_TABLES`).

### 7.4 Diagramas
- `scripts/diagramas.py` genera el MER y el EER con Graphviz **leyendo la estructura de la base ya creada**; por eso los diagramas y el `.sql` siempre coinciden.
- `scripts/tablas_mer.py` genera la tabla de entidades del PDF del MER y se detiene si alguna tabla no coincide.

### 7.5 El programa en Java
- Misma estructura que GameZone: **Maven + Swing + JDBC**, con los paquetes `conexion`, `modelo`, `dao` y `vista`.
- Todas las consultas usan `PreparedStatement`, lo que evita la inyección de SQL.
- **Transacciones** (`setAutoCommit(false)`, `commit`, `rollback`) en las operaciones que tocan varias tablas:
  - Entrega: entrega + detalle + saldo de puntos del participante.
  - Participante: supertipo + subtipo.
  - Canje: canje + saldo + stock, con `SELECT … FOR UPDATE` para bloquear las filas.
- Se probó el CRUD completo de forma automática y se verificó con SQL que los saldos de puntos quedaran consistentes: **0 inconsistencias**.

### 7.6 Análisis de datos
- Cuaderno de Jupyter con **pandas** y **Matplotlib**, conectado a MySQL con SQLAlchemy y PyMySQL, más una copia en CSV para que funcione sin base.
- Hallazgos con los datos de ejemplo: promedio de 562 kg al mes; el 20 % de los participantes aporta el 58 % de los kilos; las empresas aportan en promedio 432 kg contra 50 kg de un ciudadano; la merma promedio es de 2.55 %.

### 7.7 Informe y presentación
- **Informe** en LaTeX (`informe/informe.tex`, se compila con XeLaTeX) con el formato pedido: portada con la misma distribución, índices, Times New Roman, 12/14 pt, interlineado 1.15, márgenes de 2 cm, página abajo a la derecha y referencias APA 7.
- **Presentación** de 21 diapositivas con notas del orador en cada una.

---

## 8. Guion para la presentación

**Duración sugerida:** 12–15 minutos (unos 9 de diapositivas y 3 de demo).
**Reparto sugerido:** Christopher, diapositivas 1–9 (problema, identidad, base de datos); Uriel, 10–21 (prototipo, demo, análisis, cierre). Ajústenlo como prefieran.

Las notas de cada diapositiva también están dentro de la presentación (modo *Present* → notas del orador).

**1. Plataforma de acopio y reciclaje para Querétaro**  
Buenos días. Somos Christopher Martínez y Uriel Moreno y les presentamos CircuLab QRO, una plataforma de acopio y reciclaje para el estado de Querétaro. En los próximos minutos les mostraremos el problema que encontramos en los datos, la base de datos que diseñamos, el prototipo funcionando y el análisis de datos.

**2. Casi todo termina en el relleno sanitario**  
Analizamos datos oficiales. En los Censos Económicos 2024, el 75.2 % de las unidades económicas mandó sus residuos al relleno sanitario y solo el 19.6 % los entregó a empresas especializadas. Pero la industria del reciclaje sí existe: Data México registra 1,766 unidades en manejo de residuos y en el DENUE encontramos 30 recicladores en Querétaro. Es decir, hay quien genera residuos y hay quien los compra, pero no están conectados.

**3. CircuLab QRO conecta a quien genera con quien recicla**  
Nuestra respuesta es CircuLab QRO. Los participantes llevan su material a un punto de acopio; ahí se registra cuántos kilos entregó de cada material y gana puntos que canjea por recompensas. El material se agrupa en lotes que recogen los recicladores del DENUE. Y todo queda registrado, así que podemos medir cuánto se recupera.

**4. objetivo**  
El objetivo es registrar las entregas, dar seguimiento a los lotes y medir el material recuperado. Se alinea con tres ODS: el 12, porque promueve el reciclaje; el 11, porque da información a los municipios sobre sus residuos; y el 9, porque hace más eficiente a la industria del reciclaje.

**5. Nombre, logo, slogan y colores**  
Le dimos identidad como si fuera un proyecto real. El nombre combina economía circular, laboratorio y Querétaro. El slogan es «Cada kilo cuenta, cada colonia suma». La paleta usa el verde como color dominante, el azul petróleo para textos y el ámbar para resaltar; es la misma que usa la aplicación.

**6. Cinco perfiles, diez historias**  
Identificamos cinco perfiles: operador del punto de acopio, ciudadano, escuela o empresa, coordinador municipal y empresa recicladora. Aquí están las historias principales; cada una tiene un criterio de aceptación que después se convirtió en una regla de la base de datos o del programa, por ejemplo que el saldo de puntos nunca quede negativo.

**7. circulab_qro en números**  
La base de datos se llama circulab_qro y está en MySQL 8. Tiene 20 tablas normalizadas hasta tercera forma normal, tres relaciones de muchos a muchos resueltas con tablas intermedias, una especialización y tres vistas. Usamos restricciones para que la base misma proteja los datos: por ejemplo, un CHECK impide pesos negativos y una llave foránea con RESTRICT impide borrar un punto que tiene entregas.

**8. 20 entidades, sus llaves y sus relaciones**  
Este es el MER completo con las 20 entidades. Cada una tiene todos sus atributos, la llave primaria subrayada y las foráneas marcadas. Las líneas dicen qué relación es y su cardinalidad: por ejemplo, un participante realiza muchas entregas, una entrega contiene muchos materiales y un material está en muchas entregas, por eso existe detalle_entrega con el peso. Un detalle importante: el diagrama lo generamos leyendo la base de datos ya creada, para garantizar que coincida con el script.

**9. La especialización del participante**  
En el EER mostramos el modelo lógico con tipos de datos y la parte extendida: la especialización. Participante es el supertipo con los datos comunes y se especializa en ciudadano, escuela y empresa, cada uno con sus atributos propios. Es total, porque todo participante tiene un tipo, y disjunta, porque solo puede ser uno. La implementamos con una tabla por subtipo que usa la misma llave como primaria y foránea.

**10. Java 17 + Swing + JDBC + MySQL**  
El prototipo está hecho en Java 17 con Swing y se conecta a MySQL por JDBC. Lo organizamos en cuatro paquetes: conexión, modelo, DAO y vista. Tiene cinco pestañas: tres CRUD completos, un módulo de canjes y las estadísticas. Todas las consultas usan PreparedStatement, que evita la inyección de SQL, y las operaciones que tocan varias tablas van en transacción.

**11. crud-entregas**  
Este es el CRUD principal. Una entrega puede llevar varios materiales con su peso. Al guardar, el programa valida que el punto acepte el material, calcula los puntos, inserta la entrega y su detalle y suma los puntos al participante, todo en una transacción. Al editar o borrar, los puntos se recalculan. Aquí se ve cuando le agregamos aluminio a una entrega.

**12. crud-participantes**  
Este CRUD es donde se ve el EER funcionando. Elegimos el tipo de participante y el formulario muestra solo los campos de ese subtipo. Al guardar se inserta primero en participante y después en empresa, escuela o ciudadano, en la misma transacción. Si cambian el tipo, se borra el registro del subtipo anterior, porque la especialización es disjunta.

**13. canjes**  
Los puntos sirven para algo: el módulo de canjes. Antes de canjear se bloquean las filas del participante y de la recompensa, se valida que alcance el saldo y que haya stock, y se actualizan ambos. Si el saldo no alcanza, como en la imagen de la derecha, se rechaza y no se guarda nada. Si se cancela un canje, se devuelven los puntos y la pieza.

**14. integridad**  
Algo que nos interesaba demostrar es que la base de datos misma protege los datos. Si intento borrar a un participante que ya tiene entregas, la llave foránea con RESTRICT lo impide, y el programa explica por qué y sugiere marcarlo como inactivo. Después de probar todo el CRUD revisamos con una consulta que los saldos de puntos cuadraran, y no hubo ninguna inconsistencia.

**15. Kilogramos por tipo de participante**  
Incluimos diez consultas de ejemplo. Esta usa el discriminador de la especialización para comparar a ciudadanos, escuelas y empresas: aunque hay más ciudadanos, cada empresa aporta en promedio 432 kilos contra 50 de un ciudadano. Las otras consultas usan LEFT JOIN, subconsultas con NOT EXISTS, GROUP_CONCAT y vistas.

**16. estadisticas**  
La pestaña de estadísticas se alimenta de las vistas de la base. Muestra los indicadores generales, los kilos por categoría y por mes, el acopio por municipio y el top 10 de participantes. Se actualiza en cuanto registramos una entrega nueva.

**17. Lo que dicen los datos de la plataforma**  
Además del panel, hicimos un análisis en un cuaderno de Jupyter con pandas, conectado a la base. La primera parte usa los datos oficiales para dimensionar el problema; la segunda analiza la operación. Encontramos que el promedio es de 562 kilos al mes, que el 20 % de los participantes aporta el 58 % del material, lo que sugiere vincular más empresas y escuelas, y que la merma en las recolecciones es de 2.55 %. Aclaramos que esta parte se basa en datos de ejemplo.

**18. Técnica, económica y social**  
Evaluamos la viabilidad en tres dimensiones. Técnica: usamos herramientas maduras y el prototipo ya cubre los procesos centrales. Económica: no hay costo de licencias y la operación puede financiarse con convenios. Social: resuelve la duda de dónde y cómo reciclar y da incentivos. El riesgo principal es la baja participación al inicio, que se mitiga con puntos móviles y campañas.

**19. Un intermediario de información entre quien genera y quien recicla**  
El impacto se puede medir con la misma base de datos. Para el ODS 12, los kilos desviados del relleno sanitario; para el ODS 11, la información por municipio y colonia; para el ODS 9, la logística de lotes, recolecciones y precios. Para la industria, CircuLab funciona como intermediario de información: los recicladores reciben material clasificado y las empresas obtienen un registro de lo que reciclan.

**20. Guion de la demo (3 minutos)**  
Ahora les mostramos el prototipo funcionando. Seguimos este orden: alta de una empresa, una entrega con dos materiales, la actualización con aluminio, un canje y un canje rechazado, el intento de borrar un punto con entregas y, al final, las estadísticas ya actualizadas.

**21. Los datos mostraron el problema; la base de datos permite medir la solución.**  
Para cerrar: partimos de datos oficiales que muestran que casi todo termina en el relleno sanitario, diseñamos una base de datos de 20 tablas cuyo MER y EER coinciden con el script, construimos un prototipo con tres CRUD y canjes que mantienen la integridad de los datos, y con el análisis obtuvimos recomendaciones concretas. Como trabajo futuro, la llevaríamos a una versión web. Muchas gracias, ¿tienen alguna pregunta?


### Orden de la demo en vivo (diapositiva 20)
1. **Participantes:** alta de una empresa (el formulario cambia por subtipo).
2. **Entregas:** entrega de esa empresa con PET y cartón → se ven los puntos otorgados.
3. **Actualizar:** agregar aluminio → los puntos se recalculan.
4. **Canjes:** canjear una recompensa y luego intentar uno sin saldo.
5. **Integridad:** intentar borrar un punto de acopio con entregas.
6. **Estadísticas:** los indicadores ya incluyen la entrega nueva.

### Preguntas probables y cómo responderlas
- **¿Por qué 20 tablas y no 15?** Cada tabla sale de un proceso del software; las tres tablas intermedias resuelven relaciones de muchos a muchos y los subtipos implementan la especialización.
- **¿Qué es la especialización?** `participante` guarda lo común y cada subtipo lo propio. Es total (todos tienen tipo) y disjunta (solo uno).
- **¿Por qué guardan los puntos en dos lugares?** Es una redundancia controlada: la entrega conserva los puntos con los que se calculó (el valor por kilo puede cambiar) y el participante guarda su saldo. Se mantienen consistentes con transacciones.
- **¿Los datos son reales?** Los recicladores sí (DENUE). Participantes y entregas son datos de ejemplo generados con un programa, y así se aclara en el informe.
- **¿Qué pasa si falla algo a la mitad de una entrega?** Se hace `ROLLBACK`: no queda nada a medias.
- **¿Cómo evitan la inyección de SQL?** Con `PreparedStatement` y parámetros `?`.

### Checklist el día de la presentación
- [ ] MySQL encendido (servicio **MySQL80**).
- [ ] Ejecutar `01_estructura.sql` y `02_datos_ejemplo.sql` para empezar con datos limpios.
- [ ] Contraseña puesta en `Conexion.java` y `PruebaConexion` en verde.
- [ ] Aplicación abierta en IntelliJ (`Main`).
- [ ] Presentación abierta en el navegador; el PDF de respaldo a la mano por si no hay internet.
- [ ] `analisis/analisis_circulab.html` abierto en otra pestaña.

---

## 9. Para entregar
- **Informe:** `informe/informe.pdf`
- **Base de datos:** `database/01_estructura.sql` y `database/02_datos_ejemplo.sql`
- **Prototipo:** la carpeta del proyecto completa (o el enlace de GitHub)
- **Comentario de entrega:** *Proyecto: CircuLab QRO - Plataforma de acopio y reciclaje para Querétaro. Integrantes: Martínez Olmedo Christopher Ian; Moreno Gonzalez Uriel.*
