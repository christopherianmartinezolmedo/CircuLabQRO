import nbformat as nbf

nb = nbf.v4.new_notebook()
C = []
md = lambda s: C.append(nbf.v4.new_markdown_cell(s))
code = lambda s: C.append(nbf.v4.new_code_cell(s))

md("""# CircuLab QRO: análisis de datos

**Proyecto:** CircuLab QRO, plataforma de acopio y reciclaje para Querétaro
**Materia:** Administración de bases de datos · UPQ · IDIA 222
**Integrantes:** Martínez Olmedo Christopher Ian, Moreno Gonzalez Uriel

Este cuaderno tiene dos partes:

1. **Análisis del problema** con datos oficiales (INEGI y DENUE), que justifica el software.
2. **Análisis de la operación** con los datos de la base `circulab_qro`, que muestra qué información obtiene un municipio o un reciclador con la plataforma.

> **Nota:** los recicladores provienen del DENUE (datos reales). Los participantes, entregas, lotes y canjes son **datos de ejemplo** generados con semilla fija; los resultados de la segunda parte ilustran el tipo de análisis que permite la base de datos, no la situación real de Querétaro.""")

md("""## 0. Configuración y carga de datos

El cuaderno intenta conectarse a MySQL. Si no hay conexión (por ejemplo, si solo quieres ver el análisis), usa los archivos CSV de la carpeta `datos/`, que son una exportación de la misma base de datos.

Cambia `PASSWORD` por la contraseña de tu MySQL si quieres trabajar con la base en vivo.""")

code("""import warnings
from pathlib import Path

import pandas as pd
import matplotlib.pyplot as plt
import matplotlib.ticker as mtick

warnings.filterwarnings("ignore")

USUARIO, PASSWORD, HOST, BASE = "root", "", "localhost", "circulab_qro"
CARPETA_CSV = Path("datos")

try:
    import sqlalchemy as sa
    motor = sa.create_engine(f"mysql+pymysql://{USUARIO}:{PASSWORD}@{HOST}/{BASE}?charset=utf8mb4")
    with motor.connect() as cn:
        cn.execute(sa.text("SELECT 1"))
    ORIGEN = "MySQL (base circulab_qro)"
except Exception as ex:
    motor = None
    ORIGEN = "archivos CSV de la carpeta datos/"

def cargar(tabla):
    if motor is not None:
        return pd.read_sql(f"SELECT * FROM {tabla}", motor)
    return pd.read_csv(CARPETA_CSV / f"{tabla}.csv")

tablas = ["municipio", "colonia", "participante", "ciudadano", "escuela", "empresa", "categoria_material",
          "tipo_material", "punto_acopio", "reciclador", "entrega", "detalle_entrega", "lote", "recoleccion",
          "recompensa", "canje"]
d = {t: cargar(t) for t in tablas}
d["entrega"]["fecha_entrega"] = pd.to_datetime(d["entrega"]["fecha_entrega"])
print("Datos cargados desde:", ORIGEN)
pd.DataFrame({"tabla": tablas, "registros": [len(d[t]) for t in tablas]}).set_index("tabla").T""")

code("""# Estilo de las gráficas: identidad de CircuLab QRO, ejes discretos y etiquetas directas
VERDE, PETROLEO, TEXTO, GRIS = "#1E8C5A", "#0F4C5C", "#2B2B2B", "#8A8A8A"
SERIES = ["#257de0", "#f47230", "#00b894"]   # paleta categórica validada (orden fijo)

plt.rcParams.update({
    "figure.figsize": (9, 4.2), "figure.dpi": 110, "axes.spines.top": False, "axes.spines.right": False,
    "axes.edgecolor": "#BBBBBB", "axes.labelcolor": TEXTO, "xtick.color": "#555555", "ytick.color": "#555555",
    "axes.grid": True, "grid.color": "#E6E6E6", "grid.linewidth": 0.8, "axes.axisbelow": True,
    "font.size": 10, "axes.titlesize": 12, "axes.titleweight": "bold", "axes.titlecolor": TEXTO,
})

def barras_h(serie, titulo, formato="{:,.0f} kg", color=VERDE):
    fig, ax = plt.subplots()
    serie = serie.sort_values()
    ax.barh(serie.index, serie.values, color=color, height=0.6)
    for y, v in enumerate(serie.values):
        ax.text(v, y, "  " + formato.format(v), va="center", color=TEXTO, fontsize=9)
    ax.set_title(titulo, loc="left")
    ax.grid(axis="y", visible=False)
    ax.set_xlim(0, serie.max() * 1.18)
    ax.xaxis.set_major_formatter(mtick.FuncFormatter(lambda x, _: f"{x:,.0f}"))
    plt.tight_layout()
    plt.show()""")

md("""## 1. El problema: ¿a dónde van los residuos de las unidades económicas?

Según los Censos Económicos 2024 (INEGI, 2026), el relleno sanitario fue el destino principal de los residuos del **75.2 %** de las unidades económicas y solo el **19.6 %** los entregó a empresas especializadas en su manejo. El reciclaje dentro del propio proceso apenas representó el 1.0 %.""")

code("""destino = pd.Series({
    "Relleno sanitario (basurero)": 75.2,
    "Entrega a empresas de manejo y transporte": 19.6,
    "Otros": 2.2,
    "Reúso en el proceso de producción": 1.9,
    "Reciclaje en el proceso": 1.0,
})
barras_h(destino, "Destino principal de los residuos de las unidades económicas, 2023 (%)", formato="{:.1f} %",
         color=PETROLEO)
print("Fuente: INEGI (2026), Censos Económicos 2024.")""")

md("""### Recicladores en Querétaro (DENUE)

La industria sí existe: una consulta al DENUE con el término «reciclaje» devuelve 30 establecimientos en Querétaro. Se concentran en el corredor Querétaro – El Marqués – San Juan del Río, lo que deja municipios de la Sierra Gorda sin opciones cercanas.""")

code("""rec = d["reciclador"].merge(d["municipio"], on="municipio_id", suffixes=("", "_mun"))
por_mun = rec.groupby("nombre_mun").size()
barras_h(por_mun, "Recicladores registrados en el DENUE por municipio", formato="{:.0f}")
print(f"Total: {len(rec)} recicladores en {por_mun.size} de los 18 municipios del estado.")""")

md("""**Conclusión de la parte 1:** hay generadores de residuos y hay recicladores, pero casi todo termina en el relleno sanitario. Falta un sistema que los conecte y que mida cuánto material se recupera: ese es el objetivo de CircuLab QRO.

---
## 2. Análisis de la operación de CircuLab QRO

### 2.1 Indicadores generales""")

code("""det = (d["detalle_entrega"]
       .merge(d["entrega"], on="entrega_id")
       .merge(d["tipo_material"], on="material_id", suffixes=("", "_mat"))
       .merge(d["categoria_material"], on="categoria_id", suffixes=("", "_cat"))
       .merge(d["participante"][["participante_id", "tipo_participante"]], on="participante_id")
       .merge(d["punto_acopio"][["punto_id", "nombre", "tipo_punto", "colonia_id"]], on="punto_id", suffixes=("", "_punto"))
       .merge(d["colonia"][["colonia_id", "municipio_id"]], on="colonia_id")
       .merge(d["municipio"][["municipio_id", "nombre"]], on="municipio_id", suffixes=("", "_mun")))
det = det.rename(columns={"nombre": "material", "nombre_cat": "categoria", "nombre_punto": "punto",
                          "nombre_mun": "municipio"})

rc = d["recoleccion"]
indicadores = pd.Series({
    "Kilogramos recuperados": f"{det.peso_kg.sum():,.1f}",
    "Entregas registradas": f"{d['entrega'].entrega_id.nunique():,}",
    "Participantes": f"{d['participante'].shape[0]}",
    "Kg promedio por entrega": f"{det.groupby('entrega_id').peso_kg.sum().mean():.1f}",
    "Recolecciones realizadas": f"{(rc.estado == 'REALIZADA').sum()}",
    "Kg enviados a recicladores": f"{rc.loc[rc.estado == 'REALIZADA', 'peso_recibido_kg'].sum():,.1f}",
})
indicadores.to_frame("valor")""")

md("### 2.2 ¿Qué materiales se recuperan más?")

code("""por_cat = det.groupby("categoria").peso_kg.sum()
barras_h(por_cat, "Kilogramos recuperados por categoría de material")
top_mat = det.groupby("material").peso_kg.sum().sort_values(ascending=False)
print("Materiales con más kilogramos:")
(top_mat.head(5).round(1).to_frame("kg"))""")

md("""El papel y cartón y los metales concentran el mayor volumen. Por eso conviene que todos los puntos acepten estos materiales y que se prioricen recicladores que los compren.

### 2.3 Evolución mensual""")

code("""mensual = det.set_index("fecha_entrega").resample("MS").peso_kg.sum()
mensual = mensual[mensual.index < "2026-12-01"]
fig, ax = plt.subplots()
ax.plot(mensual.index, mensual.values, color=VERDE, linewidth=2, marker="o", markersize=6)
prom = mensual.mean()
ax.axhline(prom, color=GRIS, linewidth=1, linestyle="--")
ax.text(mensual.index[0], prom, f"  promedio {prom:,.0f} kg", va="bottom", color=GRIS, fontsize=9)
ax.set_title("Kilogramos recuperados por mes, 2026", loc="left")
ax.yaxis.set_major_formatter(mtick.FuncFormatter(lambda x, _: f"{x:,.0f}"))
ax.set_ylim(0, mensual.max() * 1.2)
MESES = ["ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"]
ax.set_xticks(mensual.index)
ax.set_xticklabels([MESES[m.month - 1] for m in mensual.index])
plt.tight_layout(); plt.show()
NOMBRES = ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre",
           "noviembre", "diciembre"]
print(f"Mes con más acopio: {NOMBRES[mensual.idxmax().month - 1]} ({mensual.max():,.1f} kg); "
      f"mes con menos: {NOMBRES[mensual.idxmin().month - 1]} ({mensual.min():,.1f} kg).")
print("Nota: enero está incompleto porque los registros de ejemplo inician el 15 de enero.")""")

md("### 2.4 Acopio por municipio y por punto")

code("""barras_h(det.groupby("municipio").peso_kg.sum(), "Kilogramos recuperados por municipio")
por_punto = det.groupby(["punto", "tipo_punto"]).peso_kg.sum().reset_index().sort_values("peso_kg", ascending=False)
por_punto.rename(columns={"peso_kg": "kg"}).round(1).reset_index(drop=True)""")

md("""El municipio de Querétaro concentra la mayor parte del acopio. Municipios como Tequisquiapan o San Juan del Río tienen menos participación, por lo que serían candidatos para campañas o puntos móviles adicionales.

### 2.5 ¿Quién aporta más? (especialización del EER)""")

code("""tipo = det.groupby("tipo_participante").agg(kg=("peso_kg", "sum"), participantes=("participante_id", "nunique"))
tipo["kg_por_participante"] = tipo.kg / tipo.participantes
tipo = tipo.reindex(["CIUDADANO", "ESCUELA", "EMPRESA"])

fig, axes = plt.subplots(1, 2, figsize=(10, 3.8))
nombres = ["Ciudadanos", "Escuelas", "Empresas"]
for ax, col, titulo in [(axes[0], "kg", "Kg totales"), (axes[1], "kg_por_participante", "Kg por participante")]:
    ax.bar(nombres, tipo[col].values, color=SERIES, width=0.55)
    for x, v in enumerate(tipo[col].values):
        ax.text(x, v, f"{v:,.0f}", ha="center", va="bottom", color=TEXTO, fontsize=9)
    ax.set_title(titulo, loc="left")
    ax.grid(axis="x", visible=False)
    ax.set_ylim(0, tipo[col].max() * 1.18)
    ax.yaxis.set_major_formatter(mtick.FuncFormatter(lambda x, _: f"{x:,.0f}"))
plt.suptitle("Aportación por tipo de participante", x=0.01, ha="left", fontweight="bold", color=TEXTO)
plt.tight_layout(); plt.show()
tipo.round(1)""")

md("""Aunque los ciudadanos son mayoría, cada empresa aporta en promedio varias veces más kilogramos. Vincular empresas tiene el mayor efecto en el volumen recuperado.

#### Concentración de la aportación (principio de Pareto)""")

code("""aporte = det.groupby("participante_id").peso_kg.sum().sort_values(ascending=False)
acumulado = aporte.cumsum() / aporte.sum() * 100
n20 = max(1, round(len(aporte) * 0.2))
print(f"El 20 % de los participantes ({n20} de {len(aporte)}) aporta el {acumulado.iloc[n20 - 1]:.1f} % de los kilogramos.")

fig, ax = plt.subplots()
x = range(1, len(acumulado) + 1)
ax.plot(x, acumulado.values, color=VERDE, linewidth=2)
ax.axvline(n20, color=GRIS, linestyle="--", linewidth=1)
ax.text(n20, 5, f"  20 % de los participantes", color=GRIS, fontsize=9)
ax.set_title("Porcentaje acumulado de kilogramos aportados", loc="left")
ax.set_xlabel("Participantes ordenados de mayor a menor aportación")
ax.yaxis.set_major_formatter(mtick.PercentFormatter())
ax.set_ylim(0, 105)
plt.tight_layout(); plt.show()""")

md("### 2.6 Logística: lotes y merma en las recolecciones")

code("""lotes = d["lote"]
print("Lotes por estado:")
display(lotes.estado.value_counts().to_frame("lotes"))

real = rc[rc.estado == "REALIZADA"].merge(lotes[["lote_id", "peso_total_kg"]], on="lote_id")
real["merma_pct"] = (real.peso_total_kg - real.peso_recibido_kg) / real.peso_total_kg * 100
print(f"Merma promedio entre el peso del lote y el peso recibido por el reciclador: {real.merma_pct.mean():.2f} %")
fig, ax = plt.subplots()
ax.hist(real.merma_pct, bins=12, color=VERDE, edgecolor="white", linewidth=2)
ax.set_title("Distribución de la merma por recolección (%)", loc="left")
ax.set_xlabel("Merma (%)"); ax.set_ylabel("Recolecciones")
ax.grid(axis="x", visible=False)
plt.tight_layout(); plt.show()""")

md("### 2.7 Incentivos: recompensas canjeadas")

code("""canjes = d["canje"].merge(d["recompensa"][["recompensa_id", "nombre"]], on="recompensa_id")
barras_h(canjes.groupby("nombre").size().reindex(d["recompensa"].nombre, fill_value=0),
         "Canjes por recompensa", formato="{:.0f}", color=PETROLEO)
saldo = d["participante"].puntos_acumulados
print(f"Puntos canjeados: {canjes.puntos_usados.sum():,}; saldo pendiente en la plataforma: {saldo.sum():,} puntos.")""")

md("""## 3. Conclusiones del análisis

1. **El problema es real y medible:** el 75.2 % de las unidades económicas envía sus residuos al relleno sanitario (INEGI, 2026), mientras que en Querétaro existen al menos 30 recicladores registrados en el DENUE.
2. **La base de datos permite medir el impacto:** con los datos de ejemplo, la plataforma registra más de 6 toneladas recuperadas y puede desglosarlas por material, mes, municipio, punto y tipo de participante.
3. **Recomendaciones que surgen de los datos:**
   - Priorizar papel y cartón y metales, que concentran el mayor volumen.
   - Abrir puntos móviles en los municipios con menos acopio.
   - Vincular más empresas y escuelas, que aportan varias veces más kilogramos por participante.
   - Programar las recolecciones a partir de los lotes cerrados y vigilar la merma.

### Referencias
- Instituto Nacional de Estadística y Geografía. (2026). *Estadísticas a propósito del medio ambiente* [Comunicado de prensa núm. 30/26].
- Instituto Nacional de Estadística y Geografía. (s.f.). *Directorio Estadístico Nacional de Unidades Económicas (DENUE)*. Recuperado el 30 de noviembre de 2026.""")

nb["cells"] = C
nb["metadata"]["kernelspec"] = {"name": "python3", "display_name": "Python 3", "language": "python"}
nbf.write(nb, "/home/claude/circulabqro/analisis/analisis_circulab.ipynb")
print("ok")
