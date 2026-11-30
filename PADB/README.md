# PADB - Entrega: MER y estructura de la base de datos

Archivos que cada integrante debe subir de manera individual:

| Archivo | Contenido |
|---|---|
| `MER_CircuLabQRO.pdf` | Modelo Entidad-Relación: diagrama completo (20 entidades con atributos, PK, FK, relaciones y cardinalidades), justificación de cada entidad, tabla de relaciones y normalización. |
| `CircuLabQRO_estructura.sql` | Script de creación de la base de datos `circulab_qro` (MySQL 8): 20 tablas con campos, tipos de datos, PK, FK y restricciones, además de índices y vistas. Solo estructura, sin datos. |

**Comentario para la plataforma** (está también en `comentario_entrega.txt`):

> Proyecto: CircuLab QRO - Plataforma de acopio y reciclaje para Querétaro. Integrantes: Martínez Olmedo Christopher Ian; Moreno Gonzalez Uriel.

**Cómo probar el script:** en MySQL Workbench, abre `CircuLabQRO_estructura.sql` y ejecútalo completo (botón del rayo). Se crea la base `circulab_qro`. Ojo: el script empieza con `DROP DATABASE IF EXISTS circulab_qro`, así que borra esa base si ya existía.

El MER y el script coinciden: el diagrama y las tablas del PDF se generaron leyendo la estructura de la base creada con este mismo script (`scripts/diagramas.py` y `scripts/tablas_mer.py`).
