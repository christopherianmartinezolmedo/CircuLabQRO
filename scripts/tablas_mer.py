"""
Genera informe/mer_tablas.tex (tablas del documento del MER) leyendo la estructura real de
circulab_qro, para que el documento coincida siempre con el script SQL.
Uso:  python scripts/tablas_mer.py   (requiere la base creada con database/01_estructura.sql)
"""
import subprocess
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent


def consulta(sql):
    out = subprocess.run(["mysql", "-uroot", "-N", "-B", "--default-character-set=utf8mb4", "-e", sql],
                         capture_output=True, text=True, check=True).stdout
    return [l.split("\t") for l in out.rstrip("\n").splitlines()]


def tex(s):
    return s.replace("_", r"\_").replace("%", r"\%")


ORDEN = ["municipio", "colonia", "participante", "ciudadano", "escuela", "empresa", "categoria_material",
         "tipo_material", "punto_acopio", "horario_punto", "punto_material", "reciclador", "reciclador_material",
         "vehiculo", "entrega", "detalle_entrega", "lote", "recoleccion", "recompensa", "canje"]

JUSTIFICACION = {
    "municipio": "Catálogo de los 18 municipios de Querétaro con su clave INEGI. Permite agrupar las estadísticas de acopio por municipio y ubicar a los recicladores.",
    "colonia": "Ubica a participantes y puntos de acopio con su código postal. Al separarla, el municipio no se repite en cada registro (3FN).",
    "participante": "Supertipo de quien entrega material. Guarda los datos comunes (correo, colonia) y el saldo de puntos que se usa en el proceso de canje.",
    "ciudadano": "Subtipo para personas físicas; guarda nombre, apellidos y fecha de nacimiento.",
    "escuela": "Subtipo para instituciones educativas; guarda la clave CCT, el nivel educativo y el número de alumnos.",
    "empresa": "Subtipo para unidades económicas; guarda la razón social, el RFC, el giro y el número de empleados.",
    "categoria_material": "Agrupa los materiales (plástico, papel y cartón, vidrio, metal, etc.) para las estadísticas por categoría.",
    "tipo_material": "Material específico que se recibe (PET, cartón, aluminio, etc.). Sus puntos por kilogramo se usan para calcular los incentivos.",
    "punto_acopio": "Lugar fijo o móvil donde se reciben las entregas; es el objeto del CRUD de puntos de acopio.",
    "horario_punto": "Días y horas de atención de cada punto. Se separa para no tener siete columnas de horario en el punto (1FN).",
    "punto_material": "Resuelve la relación M:N entre puntos y materiales. El software la consulta para validar que el punto acepte el material entregado.",
    "reciclador": "Empresas recicladoras obtenidas del DENUE (INEGI) que compran el material acopiado.",
    "reciclador_material": "Resuelve la relación M:N entre recicladores y materiales, con el precio por kilogramo que ofrece cada uno.",
    "vehiculo": "Flota de cada reciclador; se asigna a las recolecciones de lotes.",
    "entrega": "Proceso central del software: registra quién entregó, en qué punto, cuándo y cuántos puntos recibió (CRUD de entregas).",
    "detalle_entrega": "Resuelve la relación M:N entre entregas y materiales con el peso entregado de cada material (1FN: una fila por material).",
    "lote": "Material de un mismo tipo acumulado en un punto de acopio, listo para enviarse a un reciclador.",
    "recoleccion": "Traslado de un lote a un reciclador; registra fechas y peso recibido para calcular la merma.",
    "recompensa": "Catálogo de incentivos que los participantes pueden obtener con sus puntos.",
    "canje": "Registra cada recompensa canjeada y los puntos usados, que se descuentan del saldo del participante.",
}

cols = {}
for t, c, k, nulo in consulta(
        "SELECT c.table_name, c.column_name, c.column_key, c.is_nullable FROM information_schema.columns c "
        "JOIN information_schema.tables t ON t.table_schema=c.table_schema AND t.table_name=c.table_name "
        "WHERE c.table_schema='circulab_qro' AND t.table_type='BASE TABLE' ORDER BY c.table_name, c.ordinal_position"):
    cols.setdefault(t, []).append((c, k))
fks = {(t, c): rt for t, c, rt in consulta(
    "SELECT table_name, column_name, referenced_table_name FROM information_schema.key_column_usage "
    "WHERE table_schema='circulab_qro' AND referenced_table_name IS NOT NULL")}
assert sorted(cols) == sorted(ORDEN), "Las tablas de la base no coinciden con el documento"

salida = []
for i, t in enumerate(ORDEN, 1):
    atributos = []
    for c, k in cols[t]:
        nombre = tex(c)
        if k == "PRI":
            nombre = r"\underline{" + nombre + "}"
        marcas = []
        if k == "PRI":
            marcas.append("PK")
        if (t, c) in fks:
            marcas.append("FK")
        if marcas:
            nombre += r" \textbf{(" + ", ".join(marcas) + ")}"
        atributos.append(nombre)
    salida.append(f"{i} & \\textbf{{{tex(t)}}} & {', '.join(atributos)} & {JUSTIFICACION[t]} \\\\")

(RAIZ / "informe" / "mer_tablas.tex").write_text("\n".join(salida) + "\n", encoding="utf-8")
print(f"mer_tablas.tex: {len(ORDEN)} entidades")
