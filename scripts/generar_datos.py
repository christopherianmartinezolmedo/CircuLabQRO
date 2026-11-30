"""
Genera database/02_datos_ejemplo.sql para CircuLab QRO.

- Recicladores: datos reales tomados del DENUE (INEGI) -> datos/denue_recicladores_qro.csv
- Municipios: catálogo oficial de los 18 municipios de Querétaro (claves INEGI).
- Resto de la información (participantes, puntos, entregas, etc.): datos sintéticos
  de ejemplo, generados con semilla fija para que el resultado sea reproducible.

Uso:  python scripts/generar_datos.py
"""
import csv
import random
from datetime import date, datetime, timedelta
from pathlib import Path

random.seed(2026)
RAIZ = Path(__file__).resolve().parent.parent
SALIDA = RAIZ / "database" / "02_datos_ejemplo.sql"


def q(v):
    """Convierte un valor de Python a literal SQL."""
    if v is None:
        return "NULL"
    if isinstance(v, bool):
        return "TRUE" if v else "FALSE"
    if isinstance(v, (int, float)):
        return str(v)
    if isinstance(v, (date, datetime)):
        return "'" + v.strftime("%Y-%m-%d %H:%M:%S" if isinstance(v, datetime) else "%Y-%m-%d") + "'"
    return "'" + str(v).replace("\\", "\\\\").replace("'", "''") + "'"


def insert(tabla, columnas, filas):
    lineas = [f"INSERT INTO {tabla} ({', '.join(columnas)}) VALUES"]
    lineas.append(",\n".join("    (" + ", ".join(q(v) for v in f) + ")" for f in filas) + ";")
    return "\n".join(lineas) + "\n"


sql = [
    "-- =====================================================================",
    "--  CircuLab QRO - Script 02: datos de ejemplo",
    "--  Generado por scripts/generar_datos.py (semilla 2026).",
    "--  Recicladores: DENUE (INEGI). Demás registros: datos sintéticos de prueba.",
    "-- =====================================================================",
    "SET NAMES utf8mb4;",
    "USE circulab_qro;",
    "SET FOREIGN_KEY_CHECKS = 1;",
    "",
]

# ---------------------------------------------------------------- municipios
MUNICIPIOS = [
    ("001", "Amealco de Bonfil"), ("002", "Pinal de Amoles"), ("003", "Arroyo Seco"),
    ("004", "Cadereyta de Montes"), ("005", "Colón"), ("006", "Corregidora"),
    ("007", "Ezequiel Montes"), ("008", "Huimilpan"), ("009", "Jalpan de Serra"),
    ("010", "Landa de Matamoros"), ("011", "El Marqués"), ("012", "Pedro Escobedo"),
    ("013", "Peñamiller"), ("014", "Querétaro"), ("015", "San Joaquín"),
    ("016", "San Juan del Río"), ("017", "Tequisquiapan"), ("018", "Tolimán"),
]
mun_id = {nombre: i + 1 for i, (_, nombre) in enumerate(MUNICIPIOS)}
sql.append(insert("municipio", ["municipio_id", "clave_inegi", "nombre"],
                  [(i + 1, c, n) for i, (c, n) in enumerate(MUNICIPIOS)]))

# ---------------------------------------------------------------- colonias
COLONIAS = [
    ("Querétaro", "Centro", "76000"), ("Querétaro", "Carretas", "76050"),
    ("Querétaro", "Milenio III", "76060"), ("Querétaro", "Centro Sur", "76090"),
    ("Querétaro", "Jurica", "76100"), ("Querétaro", "Álamos 2a Sección", "76160"),
    ("Querétaro", "Juriquilla", "76230"), ("Querétaro", "Lomas de Casa Blanca", "76080"),
    ("Corregidora", "El Pueblito", "76900"), ("Corregidora", "Candiles", "76903"),
    ("El Marqués", "La Cañada", "76240"), ("El Marqués", "Zibatá", "76269"),
    ("San Juan del Río", "Centro", "76800"), ("San Juan del Río", "Valle de Oro", "76802"),
    ("Tequisquiapan", "Centro", "76750"), ("Pedro Escobedo", "Centro", "76700"),
    ("Cadereyta de Montes", "Centro", "76500"), ("Tolimán", "Centro", "76600"),
    ("Huimilpan", "Centro", "76950"), ("Amealco de Bonfil", "Centro", "76850"),
]
sql.append(insert("colonia", ["colonia_id", "municipio_id", "nombre", "codigo_postal"],
                  [(i + 1, mun_id[m], n, cp) for i, (m, n, cp) in enumerate(COLONIAS)]))
colonias_por_mun = {}
for i, (m, _, _) in enumerate(COLONIAS):
    colonias_por_mun.setdefault(m, []).append(i + 1)
col_qro = colonias_por_mun["Querétaro"] + colonias_por_mun["Corregidora"] + colonias_por_mun["El Marqués"]
todas_col = list(range(1, len(COLONIAS) + 1))

# ---------------------------------------------------------------- materiales
CATEGORIAS = [
    ("Plástico", "Envases y empaques plásticos reciclables."),
    ("Papel y cartón", "Papel de oficina, periódico y cartón corrugado."),
    ("Vidrio", "Envases de vidrio limpios."),
    ("Metal", "Latas y chatarra ferrosa y no ferrosa."),
    ("Electrónicos", "Residuos de aparatos eléctricos y electrónicos."),
    ("Otros", "Materiales de manejo especial."),
]
sql.append(insert("categoria_material", ["categoria_id", "nombre", "descripcion"],
                  [(i + 1, n, d) for i, (n, d) in enumerate(CATEGORIAS)]))
# (categoría, nombre, puntos por kg, peso típico por entrega en kg, precio de compra $/kg)
MATERIALES = [
    (1, "PET", 10, 2.5, 4.50), (1, "PEAD (polietileno de alta densidad)", 8, 1.8, 3.80),
    (1, "Plástico mixto", 4, 2.0, 1.20), (2, "Cartón", 3, 6.0, 1.80),
    (2, "Papel de oficina", 4, 3.0, 2.20), (2, "Periódico y revistas", 2, 4.0, 1.00),
    (3, "Vidrio transparente", 2, 4.0, 0.60), (3, "Vidrio de color", 2, 3.0, 0.40),
    (4, "Aluminio (latas)", 20, 1.0, 18.00), (4, "Fierro y chatarra", 3, 8.0, 3.50),
    (5, "Aparatos electrónicos pequeños", 15, 2.5, 5.00), (6, "Aceite vegetal usado", 6, 2.0, 4.00),
]
sql.append(insert("tipo_material", ["material_id", "categoria_id", "nombre", "puntos_por_kg"],
                  [(i + 1, c, n, p) for i, (c, n, p, _, _) in enumerate(MATERIALES)]))
MAT_IDS = list(range(1, len(MATERIALES) + 1))
PESOS_MAT = [6, 3, 3, 6, 4, 3, 3, 2, 3, 2, 2, 1]  # frecuencia relativa de cada material

# ---------------------------------------------------------------- participantes
NOMBRES = ["María", "José", "Guadalupe", "Juan", "Fernanda", "Luis", "Ana", "Carlos", "Sofía",
           "Miguel", "Valeria", "Jorge", "Daniela", "Ricardo", "Camila", "Alejandro", "Paola",
           "Diego", "Mariana", "Eduardo", "Andrea", "Raúl", "Ximena", "Óscar", "Lucía"]
APELLIDOS = ["Hernández", "García", "Martínez", "López", "González", "Pérez", "Rodríguez",
             "Sánchez", "Ramírez", "Cruz", "Flores", "Gómez", "Morales", "Vázquez", "Reyes",
             "Jiménez", "Torres", "Díaz", "Ruiz", "Mendoza"]
ESCUELAS = [("Escuela Primaria Josefa Ortiz de Domínguez", "22EPR0101A", "PRIMARIA", 420),
            ("Escuela Secundaria Técnica 12", "22DST0012B", "SECUNDARIA", 680),
            ("Jardín de Niños Rosario Castellanos", "22DJN0203C", "PREESCOLAR", 150),
            ("Colegio de Bachilleres Plantel 5", "22ECB0005D", "MEDIA SUPERIOR", 1200),
            ("Escuela Primaria Ignacio Pérez", "22EPR0310E", "PRIMARIA", 390),
            ("Preparatoria Norte", "22EMS0021F", "MEDIA SUPERIOR", 950),
            ("Universidad Tecnológica del Bajío (ejemplo)", "22ESU0007G", "SUPERIOR", 3100),
            ("Secundaria General Felipe Carrillo Puerto", "22EES0044H", "SECUNDARIA", 540)]
EMPRESAS = [("Alimentos del Bajío S.A. de C.V.", "ABA150312KX1", "Industria alimentaria", 240),
            ("Autopartes Querétaro S.A. de C.V.", "AQU110820PL3", "Manufactura automotriz", 820),
            ("Café La Cañada S. de R.L.", "CLC190405TR7", "Restaurantes y cafeterías", 18),
            ("Hotel Plaza Fundadores S.A.", "HPF080115MN2", "Hotelería", 75),
            ("Plásticos Moldeados del Centro S.A.", "PMC120930QW5", "Manufactura de plásticos", 160),
            ("Supermercados Juriquilla S.A. de C.V.", "SJU170602HJ8", "Comercio al por menor", 130),
            ("Oficinas Corporativas Zibatá S.C.", "OCZ200211BV4", "Servicios profesionales", 60)]

participantes, ciudadanos, escuelas, empresas = [], [], [], []
pid = 0
base_reg = datetime(2026, 1, 5, 9, 0)
for i in range(30):
    pid += 1
    n, ap, am = random.choice(NOMBRES), random.choice(APELLIDOS), random.choice(APELLIDOS)
    correo = f"{n.lower()}.{ap.lower()}{pid}@correo.mx"
    correo = correo.translate(str.maketrans("áéíóúñÁÉÍÓÚÑ", "aeiounAEIOUN"))
    participantes.append([pid, "CIUDADANO", correo, f"442{random.randint(1000000, 9999999)}",
                          random.choice(col_qro if random.random() < .8 else todas_col),
                          f"Calle {random.choice(APELLIDOS)} {random.randint(1, 450)}",
                          0, base_reg + timedelta(days=random.randint(0, 120), hours=random.randint(0, 9)), True])
    ciudadanos.append((pid, n, ap, am, date(random.randint(1960, 2006), random.randint(1, 12), random.randint(1, 28))))
for nombre, cct, nivel, alumnos in ESCUELAS:
    pid += 1
    participantes.append([pid, "ESCUELA", f"contacto.{cct.lower()}@escuela.edu.mx", f"442{random.randint(1000000, 9999999)}",
                          random.choice(todas_col), f"Av. {random.choice(APELLIDOS)} {random.randint(1, 300)}",
                          0, base_reg + timedelta(days=random.randint(0, 60)), True])
    escuelas.append((pid, nombre, cct, nivel, alumnos))
for razon, rfc, giro, emp in EMPRESAS:
    pid += 1
    participantes.append([pid, "EMPRESA", f"sustentabilidad@{rfc.lower()[:6]}.com.mx", f"442{random.randint(1000000, 9999999)}",
                          random.choice(col_qro), f"Blvd. {random.choice(APELLIDOS)} {random.randint(100, 2000)}",
                          0, base_reg + timedelta(days=random.randint(0, 60)), True])
    empresas.append((pid, razon, rfc, giro, emp))
TOTAL_PART = pid

# ---------------------------------------------------------------- puntos de acopio
PUNTOS = [("Punto Limpio Centro Histórico", "FIJO", 1, "Jardín Guerrero s/n", 20.5931, -100.3925, 3000, "Laura Ríos"),
          ("Punto Limpio Carretas", "FIJO", 2, "Av. Constituyentes 120", 20.5862, -100.3711, 2500, "Hugo Salinas"),
          ("Centro de Acopio Juriquilla", "FIJO", 7, "Blvd. Juriquilla 3100", 20.7032, -100.4467, 4000, "Rosa Medina"),
          ("Punto Limpio El Pueblito", "FIJO", 9, "Jardín Principal s/n", 20.5398, -100.4434, 2000, "Iván Aguilar"),
          ("Centro de Acopio La Cañada", "FIJO", 11, "Calle Pino Suárez 45", 20.6061, -100.3258, 2000, "Marta León"),
          ("Punto Limpio San Juan del Río", "FIJO", 13, "Av. Juárez 210", 20.3887, -99.9961, 3500, "Gerardo Núñez"),
          ("Punto Limpio Tequisquiapan", "FIJO", 15, "Calle Independencia 18", 20.5208, -99.8915, 1500, "Elena Paredes"),
          ("Reciclatón Móvil Milenio", "MOVIL", 3, "Parque Milenio III (sábados)", 20.6047, -100.3711, 1200, "Brigada CircuLab"),
          ("Reciclatón Móvil Zibatá", "MOVIL", 12, "Plaza Zibatá (domingos)", 20.6857, -100.3297, 1000, "Brigada CircuLab"),
          ("Reciclatón Móvil Álamos", "MOVIL", 6, "Parque Álamos (domingos)", 20.6077, -100.3793, 1000, "Brigada CircuLab")]
sql.append(insert("participante", ["participante_id", "tipo_participante", "correo", "telefono", "colonia_id",
                                   "calle_numero", "puntos_acumulados", "fecha_registro", "activo"],
                  participantes) .replace("INSERT", "-- puntos_acumulados se actualiza al final del script\nINSERT", 1))
sql.append(insert("ciudadano", ["participante_id", "nombre", "apellido_paterno", "apellido_materno", "fecha_nacimiento"], ciudadanos))
sql.append(insert("escuela", ["participante_id", "nombre", "clave_cct", "nivel_educativo", "numero_alumnos"], escuelas))
sql.append(insert("empresa", ["participante_id", "razon_social", "rfc", "giro", "numero_empleados"], empresas))
sql.append(insert("punto_acopio", ["punto_id", "nombre", "tipo_punto", "colonia_id", "direccion", "latitud",
                                   "longitud", "capacidad_kg", "responsable", "activo"],
                  [(i + 1, *p, True) for i, p in enumerate(PUNTOS)]))

horarios = []
for i, p in enumerate(PUNTOS):
    pid_ = i + 1
    if p[1] == "FIJO":
        for d in range(1, 7):
            horarios.append((pid_, d, "09:00:00", "17:00:00" if d < 6 else "14:00:00"))
    else:
        horarios.append((pid_, 6 if "Milenio" in p[0] else 7, "09:00:00", "13:00:00"))
sql.append(insert("horario_punto", ["punto_id", "dia_semana", "hora_apertura", "hora_cierre"], horarios))

punto_mat = {}
for i, p in enumerate(PUNTOS):
    acepta = MAT_IDS if p[1] == "FIJO" and p[6] >= 3000 else sorted(random.sample(MAT_IDS, 8 if p[1] == "FIJO" else 6))
    for base in (1, 4, 9):  # PET, cartón y aluminio se aceptan en todos los puntos
        if base not in acepta:
            acepta = sorted(acepta + [base])
    punto_mat[i + 1] = acepta
sql.append(insert("punto_material", ["punto_id", "material_id"],
                  [(p, m) for p, ms in punto_mat.items() for m in ms]))

# ---------------------------------------------------------------- recicladores (DENUE)
recs = list(csv.DictReader(open(RAIZ / "datos" / "denue_recicladores_qro.csv", encoding="utf-8")))
sql.append(insert("reciclador", ["reciclador_id", "nombre", "municipio_id", "fuente", "telefono", "correo", "activo"],
                  [(i + 1, r["nombre"], mun_id[r["municipio"]], "DENUE (INEGI)", None, None, True)
                   for i, r in enumerate(recs)]))
REC_IDS = list(range(1, len(recs) + 1))
rec_mat = {}
for rid, r in zip(REC_IDS, recs):
    nom = r["nombre"]
    if "MADERA" in nom:
        mats = [10]
    elif "PLASTICO" in nom or "PET" in nom:
        mats = [1, 2, 3]
    elif "METAL" in nom or "CHATARRA" in nom or "FUNDICION" in nom or "SCRAP" in nom:
        mats = [9, 10]
    elif "CARTON" in nom:
        mats = [4, 5, 6, 9, 10]
    else:
        mats = sorted(random.sample(MAT_IDS, random.randint(3, 7)))
    rec_mat[rid] = mats
sql.append(insert("reciclador_material", ["reciclador_id", "material_id", "precio_kg"],
                  [(rid, m, round(MATERIALES[m - 1][4] * random.uniform(0.85, 1.15), 2))
                   for rid, ms in rec_mat.items() for m in ms]))
vehiculos, vid = [], 0
for rid in REC_IDS[:18]:
    for _ in range(random.randint(1, 2)):
        vid += 1
        tipo = random.choice(["CAMIONETA", "CAMION", "TORTON"])
        cap = {"CAMIONETA": 1500, "CAMION": 3500, "TORTON": 8000}[tipo]
        vehiculos.append((vid, rid, f"{random.choice('ABCDEFGHJKLMNPRSTUVWXYZ')}{random.choice('ABCDEFGHJKLMNPRSTUVWXYZ')}-{random.randint(100, 999)}-{random.choice('ABCDEFGHJKLMNPRSTUVWXYZ')}", tipo, cap))
sql.append(insert("vehiculo", ["vehiculo_id", "reciclador_id", "placas", "tipo_vehiculo", "capacidad_kg"], vehiculos))

# ---------------------------------------------------------------- entregas
entregas, detalles = [], []
puntos_part = {p: 0 for p in range(1, TOTAL_PART + 1)}
eid = 0
inicio = datetime(2026, 1, 15)
for dia in range((datetime(2026, 11, 28) - inicio).days):
    f = inicio + timedelta(days=dia)
    for _ in range(random.choice([0, 1, 1, 1, 2])):
        eid += 1
        part = random.randint(1, TOTAL_PART)
        tipo = participantes[part - 1][1]
        punto = random.choice(range(1, len(PUNTOS) + 1))
        n_mat = random.randint(1, 3)
        mats = random.sample(punto_mat[punto], n_mat)
        factor = {"CIUDADANO": 1, "ESCUELA": 4, "EMPRESA": 8}[tipo]
        pts = 0
        for m in mats:
            peso = round(MATERIALES[m - 1][3] * factor * random.uniform(0.4, 1.8), 2)
            detalles.append((eid, m, peso))
            pts += peso * MATERIALES[m - 1][2]
        pts = int(pts)
        puntos_part[part] += pts
        entregas.append((eid, part, punto, f.replace(hour=random.randint(9, 16), minute=random.choice([0, 10, 20, 30, 40, 50])), pts, None))
sql.append(insert("entrega", ["entrega_id", "participante_id", "punto_id", "fecha_entrega", "puntos_otorgados", "observaciones"], entregas))
sql.append(insert("detalle_entrega", ["entrega_id", "material_id", "peso_kg"], detalles))

# ---------------------------------------------------------------- lotes y recolecciones
lotes, recolecciones, lid = [], [], 0
for mes in range(1, 12):
    for punto in range(1, len(PUNTOS) + 1):
        for m in (1, 4, 9):
            kg = round(sum(d[2] for d in detalles
                           if d[1] == m and entregas[d[0] - 1][2] == punto
                           and entregas[d[0] - 1][3].month == mes), 2)
            if kg <= 0:
                continue
            lid += 1
            apertura = date(2026, mes, 1)
            cierre = (date(2026, mes + 1, 1) - timedelta(days=1)) if mes < 11 else None
            estado = "RECOLECTADO" if mes < 10 else ("CERRADO" if mes == 10 else "ABIERTO")
            lotes.append((lid, punto, m, apertura, cierre, kg, estado))
            if estado != "ABIERTO":
                candidatos = [r for r in REC_IDS if m in rec_mat[r]]
                rid = random.choice(candidatos)
                veh = next((v[0] for v in vehiculos if v[1] == rid), None)
                prog = cierre + timedelta(days=random.randint(2, 6))
                if estado == "RECOLECTADO":
                    recolecciones.append((lid, rid, veh, prog, prog, round(kg * random.uniform(0.95, 1.0), 2), "REALIZADA"))
                else:
                    recolecciones.append((lid, rid, veh, prog, None, None, "PROGRAMADA"))
sql.append(insert("lote", ["lote_id", "punto_id", "material_id", "fecha_apertura", "fecha_cierre", "peso_total_kg", "estado"], lotes))
sql.append(insert("recoleccion", ["lote_id", "reciclador_id", "vehiculo_id", "fecha_programada", "fecha_realizada",
                                  "peso_recibido_kg", "estado"], recolecciones))

# ---------------------------------------------------------------- recompensas y canjes
RECOMPENSAS = [("Bolsa reutilizable CircuLab", "Bolsa de tela de algodón reciclado.", 300, 200),
               ("Termo de acero inoxidable", "Termo de 500 ml.", 900, 80),
               ("Kit de composta doméstica", "Contenedor y guía de compostaje.", 1500, 40),
               ("Planta nativa de Querétaro", "Ejemplar de vivero municipal.", 500, 150),
               ("Pase a museo municipal", "Entrada a un museo participante.", 400, 120),
               ("Descuento 10 % en transporte público", "Recarga de tarjeta de transporte.", 700, 100)]
sql.append(insert("recompensa", ["recompensa_id", "nombre", "descripcion", "costo_puntos", "stock", "activa"],
                  [(i + 1, *r, True) for i, r in enumerate(RECOMPENSAS)]))
canjes = []
for part in range(1, TOTAL_PART + 1):
    for _ in range(random.randint(0, 3)):
        opciones = [(i + 1, r[2]) for i, r in enumerate(RECOMPENSAS) if r[2] <= puntos_part[part]]
        if not opciones:
            break
        rid, costo = random.choice(opciones)
        puntos_part[part] -= costo
        canjes.append((part, rid, datetime(2026, random.randint(6, 11), random.randint(1, 28), random.randint(10, 18)), costo))
sql.append(insert("canje", ["participante_id", "recompensa_id", "fecha_canje", "puntos_usados"], canjes))

# ---------------------------------------------------------------- saldo de puntos
sql.append("-- Saldo de puntos = puntos otorgados en entregas - puntos usados en canjes")
sql.append("""UPDATE participante p
SET p.puntos_acumulados =
      COALESCE((SELECT SUM(e.puntos_otorgados) FROM entrega e WHERE e.participante_id = p.participante_id), 0)
    - COALESCE((SELECT SUM(c.puntos_usados)    FROM canje c   WHERE c.participante_id = p.participante_id), 0);
""")

SALIDA.write_text("\n".join(sql), encoding="utf-8")
print(f"{SALIDA.name}: {len(entregas)} entregas, {len(detalles)} detalles, {len(lotes)} lotes, "
      f"{len(recolecciones)} recolecciones, {len(canjes)} canjes, {TOTAL_PART} participantes")
