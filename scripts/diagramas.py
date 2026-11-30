"""
Genera los diagramas de la base de datos de CircuLab QRO con Graphviz:

  docs/MER_1_ubicacion_participantes.(pdf|png)   MER en notación de Chen, por módulo
  docs/MER_2_puntos_materiales.(pdf|png)
  docs/MER_3_entregas_recompensas.(pdf|png)
  docs/MER_4_logistica.(pdf|png)
  docs/EER.(pdf|png)                             Modelo extendido (tablas, PK/FK, cardinalidades
                                                 en pata de gallo y especialización)

Lee las columnas directamente de la base circulab_qro (MySQL/MariaDB local), así el
diagrama siempre coincide con el script SQL.
Uso:  python scripts/diagramas.py   (requiere Graphviz y el cliente mysql)
"""
import subprocess
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
DOCS = RAIZ / "docs"
DOCS.mkdir(exist_ok=True)

VERDE, HOJA, PETROLEO, AMBAR, ARENA = "#1E8C5A", "#7BC043", "#0F4C5C", "#F2A541", "#F5F1E8"


def consulta(sql):
    salida = subprocess.run(["mysql", "-uroot", "-N", "-B", "-e", sql], capture_output=True, text=True, check=True).stdout
    return [linea.split("\t") for linea in salida.rstrip("\n").splitlines()]


COLS = {}
for t, c, tipo, key in consulta(
        "SELECT c.table_name, c.column_name, c.column_type, c.column_key FROM information_schema.columns c "
        "JOIN information_schema.tables t ON t.table_schema=c.table_schema AND t.table_name=c.table_name "
        "WHERE c.table_schema='circulab_qro' AND t.table_type='BASE TABLE' ORDER BY c.table_name, c.ordinal_position"):
    COLS.setdefault(t, []).append((c, tipo, key))
FKS = {(t, c): rt for t, c, rt, _ in consulta(
    "SELECT table_name, column_name, referenced_table_name, referenced_column_name "
    "FROM information_schema.key_column_usage WHERE table_schema='circulab_qro' AND referenced_table_name IS NOT NULL")}
PKS = {t: [c for c, _, k in cols if k == "PRI"] for t, cols in COLS.items()}


def render(nombre, dot, motor="dot", tam_pdf=None):
    ruta = DOCS / nombre
    ruta.with_suffix(".dot").write_text(dot, encoding="utf-8")
    for fmt in ("pdf", "png"):
        extra = ["-Gdpi=170"] if fmt == "png" else ([f"-Gsize={tam_pdf}"] if tam_pdf else [])
        subprocess.run([motor, f"-T{fmt}", *extra, str(ruta.with_suffix(".dot")), "-o", str(ruta.with_suffix("." + fmt))], check=True)
    ruta.with_suffix(".dot").unlink()


# ============================================================== MER (Chen)
def titulo_entidad(t):
    return t.replace("_", " ").upper()


def mer(nombre, titulo, entidades, relaciones, especializaciones=(), referencias=()):
    """
    entidades: tablas cuyos atributos se dibujan (columnas que no son FK; las FK se
               representan con las relaciones, como corresponde al modelo conceptual).
    relaciones: (nombre, entidad_a, card_a, entidad_b, card_b, [atributos de la relación])
    referencias: entidades de otros módulos que se dibujan sin atributos (en gris).
    """
    g = [f'graph "{nombre}" {{',
         '  graph [layout=neato, overlap=false, sep="+14", splines=true, fontname="Helvetica", '
         f'fontsize=20, labelloc=t, label=<<b>{titulo}</b>>, bgcolor="white", pad=0.3];',
         '  node [fontname="Helvetica", fontsize=11];', '  edge [color="#555555", fontname="Helvetica", fontsize=12];']
    for e in entidades:
        g.append(f'  "{e}" [shape=box, style="filled,bold", fillcolor="{VERDE}", fontcolor="white", '
                 f'color="{PETROLEO}", label="{titulo_entidad(e)}", fontsize=13, margin="0.18,0.1"];')
        for c, _, k in COLS[e]:
            if (e, c) in FKS:  # las llaves foráneas se expresan con las relaciones
                continue
            etiqueta = f"<<u>{c}</u>>" if k == "PRI" else f'"{c}"'
            g.append(f'  "{e}.{c}" [shape=ellipse, style=filled, fillcolor="{ARENA}", color="{PETROLEO}", label={etiqueta}];')
            g.append(f'  "{e}" -- "{e}.{c}" [len=1.1];')
    for e in referencias:
        g.append(f'  "{e}" [shape=box, style="filled,dashed", fillcolor="#DDDDDD", color="#777777", '
                 f'label="{titulo_entidad(e)}\\n(ver otro módulo)", fontsize=11];')
    for i, (rel, a, ca, b, cb, *attrs) in enumerate(relaciones):
        rid = f"rel{i}"
        g.append(f'  "{rid}" [shape=diamond, style=filled, fillcolor="{HOJA}", color="{PETROLEO}", '
                 f'label="{rel}", fontsize=11, margin="0.04,0.02"];')
        g.append(f'  "{a}" -- "{rid}" [label="{ca}", fontcolor="{PETROLEO}", len=1.9];')
        g.append(f'  "{rid}" -- "{b}" [label="{cb}", fontcolor="{PETROLEO}", len=1.9];')
        for at in (attrs[0] if attrs else []):
            g.append(f'  "{rid}.{at}" [shape=ellipse, style=filled, fillcolor="{ARENA}", color="{PETROLEO}", label="{at}"];')
            g.append(f'  "{rid}" -- "{rid}.{at}" [len=1.0];')
    for sup, tipo, subs in especializaciones:
        g.append(f'  "isa_{sup}" [shape=circle, label="{tipo}", style=filled, fillcolor="{AMBAR}", '
                 f'fontsize=14, width=0.45, fixedsize=true];')
        g.append(f'  "{sup}" -- "isa_{sup}" [color="{PETROLEO}:white:{PETROLEO}", penwidth=1.4, len=1.3, '
                 f'label="total", fontsize=10];')
        for s in subs:
            g.append(f'  "isa_{sup}" -- "{s}" [len=1.6, label="⊂", fontsize=14];')
    g.append("}")
    render(nombre, "\n".join(g))


mer("MER_1_ubicacion_participantes", "MER - Módulo 1: Ubicación y participantes",
    ["municipio", "colonia", "participante", "ciudadano", "escuela", "empresa"],
    [("contiene", "municipio", "1", "colonia", "N"),
     ("reside en", "colonia", "1", "participante", "N")],
    especializaciones=[("participante", "d", ["ciudadano", "escuela", "empresa"])])

mer("MER_2_puntos_materiales", "MER - Módulo 2: Puntos de acopio y materiales",
    ["punto_acopio", "horario_punto", "categoria_material", "tipo_material"],
    [("se ubica en", "punto_acopio", "N", "colonia", "1"),
     ("tiene", "punto_acopio", "1", "horario_punto", "N"),
     ("clasifica", "categoria_material", "1", "tipo_material", "N"),
     ("acepta", "punto_acopio", "M", "tipo_material", "N")],
    referencias=["colonia"])

mer("MER_3_entregas_recompensas", "MER - Módulo 3: Entregas y recompensas",
    ["entrega", "recompensa", "canje"],
    [("realiza", "participante", "1", "entrega", "N"),
     ("recibe", "punto_acopio", "1", "entrega", "N"),
     ("contiene", "entrega", "M", "tipo_material", "N", ["peso_kg"]),
     ("efectúa", "participante", "1", "canje", "N"),
     ("se canjea en", "recompensa", "1", "canje", "N")],
    referencias=["participante", "punto_acopio", "tipo_material"])

mer("MER_4_logistica", "MER - Módulo 4: Logística de reciclaje",
    ["reciclador", "vehiculo", "lote", "recoleccion"],
    [("opera en", "reciclador", "N", "municipio", "1"),
     ("posee", "reciclador", "1", "vehiculo", "N"),
     ("compra", "reciclador", "M", "tipo_material", "N", ["precio_kg"]),
     ("acumula", "punto_acopio", "1", "lote", "N"),
     ("agrupa", "tipo_material", "1", "lote", "N"),
     ("se recolecta en", "lote", "1", "recoleccion", "1"),
     ("realiza", "reciclador", "1", "recoleccion", "N"),
     ("transporta", "vehiculo", "1", "recoleccion", "N")],
    referencias=["municipio", "punto_acopio", "tipo_material"])

# ============================================================== EER (tablas)
GRUPOS = {
    "Ubicación": (["municipio", "colonia"], "#E8F1F3"),
    "Participantes (especialización)": (["participante", "ciudadano", "escuela", "empresa"], "#EAF5E3"),
    "Puntos y materiales": (["punto_acopio", "horario_punto", "punto_material", "categoria_material", "tipo_material"], "#FFF6E8"),
    "Operación e incentivos": (["entrega", "detalle_entrega", "recompensa", "canje"], "#F3EEF7"),
    "Logística": (["reciclador", "reciclador_material", "vehiculo", "lote", "recoleccion"], "#EEF0F2"),
}


def tabla_html(t):
    filas = [f'<tr><td colspan="2" bgcolor="{PETROLEO}" align="center"><font color="white"><b>{t}</b></font></td></tr>']
    for c, tipo, k in COLS[t]:
        icono = "PK" if k == "PRI" else ""
        if (t, c) in FKS:
            icono = (icono + " FK").strip()
        nombre = f"<b>{c}</b>" if k == "PRI" else c
        color = AMBAR if "PK" in icono else ("#CDE7D8" if "FK" in icono else "white")
        tipo = tipo.replace("enum(", "ENUM(").split("(")[0].upper() if tipo.startswith("enum") else tipo.upper()
        filas.append(f'<tr><td align="left" bgcolor="{color}" port="{c}">{icono} {nombre}</td>'
                     f'<td align="left"><font color="#555555">{tipo}</font></td></tr>')
    return '<<table border="0" cellborder="1" cellspacing="0" cellpadding="3">' + "".join(filas) + "</table>>"


eer = ['digraph EER {',
       '  graph [rankdir=LR, splines=ortho, nodesep=0.35, ranksep=1.1, fontname="Helvetica", fontsize=22, '
       'labelloc=t, label=<<b>EER - CircuLab QRO (circulab_qro)</b>>, pad=0.4];',
       '  node [shape=plaintext, fontname="Helvetica", fontsize=10];',
       f'  edge [color="{PETROLEO}", dir=both, arrowsize=0.9];']
for i, (grupo, (tablas, color)) in enumerate(GRUPOS.items()):
    eer.append(f'  subgraph cluster_{i} {{ label=<<b>{grupo}</b>>; style="rounded,filled"; fillcolor="{color}"; '
               f'color="#BBBBBB"; fontsize=14;')
    for t in tablas:
        eer.append(f'    "{t}" [label={tabla_html(t)}];')
    if grupo.startswith("Participantes"):
        eer.append(f'    "isa" [shape=circle, label="d", style=filled, fillcolor="{AMBAR}", width=0.4, fixedsize=true, fontsize=14];')
    eer.append("  }")

SUBTIPOS = {"ciudadano", "escuela", "empresa"}
for (t, c), rt in sorted(FKS.items()):
    if t in SUBTIPOS:
        continue
    uno_a_uno = (t == "recoleccion" and c == "lote_id")
    # Cardinalidad lado padre: exactamente uno (o cero/uno si la FK admite NULL); lado hijo: muchos
    nulo = consulta(f"SELECT is_nullable FROM information_schema.columns WHERE table_schema='circulab_qro' "
                    f"AND table_name='{t}' AND column_name='{c}'")[0][0] == "YES"
    cola = "teeodot" if nulo else "teetee"
    cabeza = "teeodot" if uno_a_uno else "crowodot"
    eer.append(f'  "{rt}" -> "{t}" [arrowtail={cola}, arrowhead={cabeza}];')
eer.append('  "participante" -> "isa" [arrowtail=teetee, arrowhead=none, penwidth=2.2, label="total"];')
for s in sorted(SUBTIPOS):
    eer.append(f'  "isa" -> "{s}" [arrowtail=none, arrowhead=teeodot];')
eer.append("}")
render("EER", "\n".join(eer))
print("Diagramas generados en", DOCS)

# ============================================================== MER completo (entrega PADB)
# Todas las entidades con sus atributos, PK/FK, nombre de la relación y cardinalidad.
RELACION = {
    ("colonia", "municipio_id"): ("contiene", "1:N"),
    ("participante", "colonia_id"): ("reside en", "N:1"),
    ("tipo_material", "categoria_id"): ("clasifica", "1:N"),
    ("punto_acopio", "colonia_id"): ("se ubica en", "N:1"),
    ("horario_punto", "punto_id"): ("tiene", "1:N"),
    ("punto_material", "punto_id"): ("acepta", "1:N"),
    ("punto_material", "material_id"): ("es aceptado", "1:N"),
    ("reciclador", "municipio_id"): ("opera en", "N:1"),
    ("reciclador_material", "reciclador_id"): ("compra", "1:N"),
    ("reciclador_material", "material_id"): ("es comprado", "1:N"),
    ("vehiculo", "reciclador_id"): ("posee", "1:N"),
    ("entrega", "participante_id"): ("realiza", "1:N"),
    ("entrega", "punto_id"): ("recibe", "1:N"),
    ("detalle_entrega", "entrega_id"): ("contiene", "1:N"),
    ("detalle_entrega", "material_id"): ("se entrega en", "1:N"),
    ("lote", "punto_id"): ("acumula", "1:N"),
    ("lote", "material_id"): ("agrupa", "1:N"),
    ("recoleccion", "lote_id"): ("se recolecta en", "1:1"),
    ("recoleccion", "reciclador_id"): ("realiza", "1:N"),
    ("recoleccion", "vehiculo_id"): ("transporta", "0..1:N"),
    ("canje", "participante_id"): ("efectúa", "1:N"),
    ("canje", "recompensa_id"): ("se canjea en", "1:N"),
}


def tabla_mer(t):
    filas = [f'<tr><td colspan="3" bgcolor="{VERDE}" align="center"><font color="white" point-size="13"><b>'
             f'{t.upper()}</b></font></td></tr>']
    for c, tipo, k in COLS[t]:
        marca = "PK" if k == "PRI" else ""
        if (t, c) in FKS:
            marca = (marca + ",FK").strip(",")
        fondo = AMBAR if "PK" in marca else ("#CDE7D8" if "FK" in marca else "white")
        nombre = f"<u>{c}</u>" if "PK" in marca else c
        if tipo.startswith("enum"):
            tipo = "ENUM"
        tipo = tipo.upper().replace("INT(11)", "INT").replace("TINYINT(4)", "TINYINT").replace("TINYINT(1)", "BOOLEAN")
        marca_html = f"<b>{marca}</b>" if marca else " "
        filas.append(f'<tr><td bgcolor="{fondo}" align="center">{marca_html}</td>'
                     f'<td align="left" bgcolor="{fondo}">{nombre}</td>'
                     f'<td align="left"><font color="#555555">{tipo}</font></td></tr>')
    return '<<table border="0" cellborder="1" cellspacing="0" cellpadding="4">' + "".join(filas) + "</table>>"


merc = ['digraph MER {',
        '  graph [rankdir=LR, splines=true, nodesep=0.5, ranksep=1.4, fontname="Helvetica", fontsize=26, '
        'labelloc=t, label=<<b>MER - CircuLab QRO</b><br/><font point-size="15">Base de datos circulab_qro · '
        '20 entidades · PK = llave primaria (subrayada), FK = llave foránea</font>>, pad=0.5, forcelabels=true];',
        '  node [shape=plaintext, fontname="Helvetica", fontsize=11];',
        f'  edge [color="{PETROLEO}", dir=both, arrowsize=1.0, fontname="Helvetica", fontsize=11, fontcolor="#7A1F2B"];']
for i, (grupo, (tablas, color)) in enumerate(GRUPOS.items()):
    merc.append(f'  subgraph cluster_{i} {{ label=<<b>{grupo}</b>>; style="rounded,filled"; fillcolor="{color}"; '
                f'color="#BBBBBB"; fontsize=16;')
    for t in tablas:
        merc.append(f'    "{t}" [label={tabla_mer(t)}];')
    if grupo.startswith("Participantes"):
        merc.append(f'    "isa" [shape=circle, label="d", style=filled, fillcolor="{AMBAR}", width=0.5, '
                    f'fixedsize=true, fontsize=16];')
    merc.append("  }")
for (t, c), rt in sorted(FKS.items()):
    if t in SUBTIPOS:
        continue
    verbo, card = RELACION[(t, c)]
    nulo = consulta(f"SELECT is_nullable FROM information_schema.columns WHERE table_schema='circulab_qro' "
                    f"AND table_name='{t}' AND column_name='{c}'")[0][0] == "YES"
    cola = "teeodot" if nulo else "teetee"
    cabeza = "teeodot" if card == "1:1" else "crowodot"
    merc.append(f'  "{rt}" -> "{t}" [arrowtail={cola}, arrowhead={cabeza}, label="{verbo}\\n({card})"];')
merc.append('  "participante" -> "isa" [arrowtail=teetee, arrowhead=none, penwidth=2.4, '
            'label="es un (total, disjunta)"];')
for s in sorted(SUBTIPOS):
    merc.append(f'  "isa" -> "{s}" [arrowtail=none, arrowhead=teetee, label="1:1"];')
merc.append("}")
render("MER_completo", "\n".join(merc), tam_pdf="16.5,16.5")  # cabe en una hoja A2/A3
print("MER completo generado")
