<p align="center">
  <img src="identidad/logo.png" alt="CircuLab QRO" width="520">
</p>

<p align="center"><b>Plataforma de acopio y reciclaje para Querétaro</b><br>
<i>Cada kilo cuenta, cada colonia suma.</i></p>

---

Proyecto de la materia **Administración de bases de datos** · Universidad Politécnica de Querétaro · Grupo IDIA 222
Asesora: Andrea García Casas · Integrantes: Martínez Olmedo Christopher Ian, Moreno Gonzalez Uriel

> Software funcional con base de datos propia, alineado a los ODS 9, 11 y 12.
>
> 📘 **Empieza aquí:** abre [`GUIA_CircuLabQRO.html`](GUIA_CircuLabQRO.html) (o [`docs/GUIA_PASO_A_PASO.md`](docs/GUIA_PASO_A_PASO.md)): dónde está cada cosa, cómo abrirla y el guion para presentar.
>
> 🎤 **Presentación:** <https://claude.ai/artifact/C3DN1skN4xgTYv6hJmHA3s> · respaldo en `presentacion/CircuLabQRO_Presentacion.pdf`

## ¿Qué problema resuelve?

Según los Censos Económicos 2024 del INEGI, el **75.2 %** de las unidades económicas manda sus residuos al relleno sanitario y solo el **19.6 %** los entrega a empresas especializadas. Mientras tanto, el DENUE registra cientos de empresas de reciclaje (30 en Querétaro con el término "reciclaje"). CircuLab QRO conecta a quienes generan residuos reciclables (ciudadanos, escuelas y empresas) con los puntos de acopio y los recicladores, registra cada kilogramo entregado y genera estadísticas para tomar decisiones.

## Contenido del repositorio

```
CircuLabQRO/
├── GUIA_CircuLabQRO.html        # Guía paso a paso (abrir en el navegador)
├── PADB/                        # Entrega del MER (PDF) y estructura (.sql)
├── analisis/                    # Análisis de datos: notebook, HTML, gráficas y CSV
├── presentacion/                # Presentación final en PDF (respaldo)
├── database/
│   ├── 01_estructura.sql        # Crea la base circulab_qro: 20 tablas, 3 vistas, índices y restricciones
│   ├── 02_datos_ejemplo.sql     # Datos de ejemplo (recicladores reales del DENUE + datos sintéticos)
│   └── 03_consultas.sql         # 10 consultas SQL de ejemplo
├── datos/denue_recicladores_qro.csv   # Recicladores de Querétaro consultados en el DENUE (INEGI)
├── docs/
│   ├── MER_1..4_*.pdf/png       # Modelo Entidad-Relación (notación de Chen, por módulos)
│   ├── EER.pdf/png              # Modelo Entidad-Relación Extendido (tablas, PK/FK, especialización)
│   ├── capturas/                # Evidencias del CRUD funcionando
│   └── GUIA_PASO_A_PASO.md      # Cómo funciona y cómo se construyó el proyecto
├── identidad/                   # Logo, isotipo y paleta de colores
├── informe/informe.pdf          # Informe final (formato de la materia) y su código LaTeX
├── scripts/                     # Generador de datos de ejemplo y de diagramas (Python)
├── src/main/java/mx/circulab/   # Prototipo en Java (Swing + JDBC)
└── pom.xml                      # Proyecto Maven (MySQL Connector/J 9.2.0)
```

## Cómo ejecutarlo

### Requisitos
- MySQL 8.0 o superior (por ejemplo, con MySQL Workbench).
- JDK 17 o superior.
- IntelliJ IDEA (o cualquier IDE con soporte para Maven).

### 1. Crear la base de datos
En MySQL Workbench abre y ejecuta, en este orden (botón del rayo ⚡):
1. `database/01_estructura.sql`
2. `database/02_datos_ejemplo.sql`
3. (Opcional) `database/03_consultas.sql` para ver las consultas de ejemplo.

O desde la terminal:
```bash
mysql -u root -p < database/01_estructura.sql
mysql -u root -p < database/02_datos_ejemplo.sql
```

### 2. Configurar la conexión
Abre `src/main/java/mx/circulab/conexion/Conexion.java` y ajusta el usuario y la contraseña de tu MySQL
(por defecto: `root` sin contraseña). También puedes pasarlos al ejecutar, sin tocar el código:
```
-Dcirculab.usuario=root -Dcirculab.password=TU_CONTRASEÑA
```
> No subas tu contraseña real al repositorio.

Para probar la conexión ejecuta la clase `mx.circulab.conexion.PruebaConexion`.

### 3. Ejecutar la aplicación
1. En IntelliJ: **File > Open** y selecciona la carpeta del proyecto. Acepta cargarlo como proyecto Maven y espera a que descargue MySQL Connector/J.
2. Ejecuta la clase `mx.circulab.Main`.

## Funcionalidades del prototipo

| Pestaña | Qué hace |
|---|---|
| **Entregas** | CRUD completo. Cada entrega lleva uno o varios materiales con su peso. Al guardar, actualizar o eliminar se recalculan los puntos del participante **dentro de una transacción** (si algo falla, `ROLLBACK`). Valida que el punto de acopio acepte el material. |
| **Participantes** | CRUD de la especialización del EER: el formulario cambia según el subtipo (ciudadano, escuela, empresa) y cada operación escribe en el supertipo y el subtipo en una transacción. |
| **Puntos de acopio** | CRUD de puntos fijos y móviles. La base de datos impide borrar un punto con entregas (integridad referencial); en ese caso se marca como inactivo. |
| **Canjes** | Canje de recompensas: valida saldo y stock con bloqueo de filas (`FOR UPDATE`); cancelar un canje devuelve puntos y pieza. |
| **Estadísticas** | Indicadores generales, kg por categoría de material, kg por mes, acopio por municipio y top 10 de participantes. |

<p align="center"><img src="docs/capturas/02_create_formulario.png" width="49%"> <img src="docs/capturas/15_estadisticas.png" width="49%"></p>

## Análisis de datos

`analisis/analisis_circulab.html` (se abre en el navegador) o `analisis/analisis_circulab.ipynb` (Jupyter). Parte 1: el problema con datos oficiales (INEGI, DENUE). Parte 2: análisis de la operación (materiales, tendencia, municipios, Pareto, merma, canjes).

## Base de datos

- **20 tablas** normalizadas hasta 3FN, **3 vistas** y **3 índices**.
- **Especialización EER:** `participante` → `ciudadano` | `escuela` | `empresa` (total y disjunta, una tabla por subtipo).
- **Relaciones M:N** resueltas con tablas intermedias: `detalle_entrega` (con `peso_kg`), `punto_material` y `reciclador_material` (con `precio_kg`).
- **Restricciones:** `PRIMARY KEY`, `FOREIGN KEY` con `ON DELETE CASCADE/RESTRICT/SET NULL`, `UNIQUE`, `CHECK` y `ENUM`.

<p align="center"><img src="docs/EER.png" width="85%"></p>

## Identidad visual

| Color | HEX | Uso |
|---|---|---|
| Verde Circular | `#1E8C5A` | Color principal |
| Verde Hoja | `#7BC043` | Acentos y gráficas |
| Azul Petróleo | `#0F4C5C` | Textos y encabezados |
| Ámbar Reciclaje | `#F2A541` | Resaltados |
| Arena | `#F5F1E8` | Fondo |

## Fuentes de datos
- INEGI. Directorio Estadístico Nacional de Unidades Económicas (DENUE): recicladores de Querétaro.
- INEGI (2026). *Estadísticas a propósito del medio ambiente*, comunicado 30/26 (Censos Económicos 2024).
- Secretaría de Economía. Data México: subsector 562, Manejo de residuos y servicios de remediación.

Los participantes, puntos de acopio, entregas, lotes y canjes son **datos sintéticos de ejemplo** generados por `scripts/generar_datos.py`; los nombres de personas, escuelas y empresas, así como las claves CCT y los RFC, son ficticios.
