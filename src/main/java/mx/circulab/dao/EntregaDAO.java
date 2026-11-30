package mx.circulab.dao;

import mx.circulab.conexion.Conexion;
import mx.circulab.modelo.DetalleEntrega;
import mx.circulab.modelo.Entrega;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de entregas (tablas entrega y detalle_entrega).
 * Cada operación se ejecuta en una transacción: además de la entrega y su detalle,
 * se actualiza el saldo de puntos del participante. Si algo falla, se hace ROLLBACK.
 */
public class EntregaDAO {

    public List<Entrega> listar(String filtro) throws SQLException {
        String sql = "SELECT e.entrega_id, e.participante_id, vp.nombre AS participante, vp.tipo_participante, " +
                "e.punto_id, pa.nombre AS punto, e.fecha_entrega, e.puntos_otorgados, e.observaciones, " +
                "GROUP_CONCAT(CONCAT(tm.nombre, ' ', de.peso_kg, ' kg') ORDER BY tm.nombre SEPARATOR '; ') AS materiales, " +
                "SUM(de.peso_kg) AS total_kg " +
                "FROM entrega e " +
                "INNER JOIN v_participante_nombre vp ON vp.participante_id = e.participante_id " +
                "INNER JOIN punto_acopio pa ON pa.punto_id = e.punto_id " +
                "LEFT JOIN detalle_entrega de ON de.entrega_id = e.entrega_id " +
                "LEFT JOIN tipo_material tm ON tm.material_id = de.material_id " +
                "WHERE vp.nombre LIKE ? OR pa.nombre LIKE ? " +
                "GROUP BY e.entrega_id, e.participante_id, vp.nombre, vp.tipo_participante, e.punto_id, pa.nombre, " +
                "e.fecha_entrega, e.puntos_otorgados, e.observaciones " +
                "ORDER BY e.fecha_entrega DESC, e.entrega_id DESC";
        List<Entrega> lista = new ArrayList<>();
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Entrega e = new Entrega();
                    e.setEntregaId(rs.getInt("entrega_id"));
                    e.setParticipanteId(rs.getInt("participante_id"));
                    e.setParticipante(rs.getString("participante"));
                    e.setTipoParticipante(rs.getString("tipo_participante"));
                    e.setPuntoId(rs.getInt("punto_id"));
                    e.setPunto(rs.getString("punto"));
                    e.setFechaEntrega(rs.getTimestamp("fecha_entrega").toLocalDateTime());
                    e.setPuntosOtorgados(rs.getInt("puntos_otorgados"));
                    e.setObservaciones(rs.getString("observaciones"));
                    e.setResumenMateriales(rs.getString("materiales"));
                    e.setTotalKg(rs.getBigDecimal("total_kg"));
                    lista.add(e);
                }
            }
        }
        return lista;
    }

    public List<DetalleEntrega> listarDetalle(int entregaId) throws SQLException {
        String sql = "SELECT de.material_id, CONCAT(tm.nombre, ' - ', cm.nombre) AS material, de.peso_kg " +
                "FROM detalle_entrega de " +
                "INNER JOIN tipo_material tm ON tm.material_id = de.material_id " +
                "INNER JOIN categoria_material cm ON cm.categoria_id = tm.categoria_id " +
                "WHERE de.entrega_id = ? ORDER BY tm.nombre";
        List<DetalleEntrega> lista = new ArrayList<>();
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, entregaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new DetalleEntrega(rs.getInt(1), rs.getString(2), rs.getBigDecimal(3)));
            }
        }
        return lista;
    }

    /** Inserta la entrega con su detalle y suma los puntos al participante. Devuelve los puntos otorgados. */
    public int insertar(Entrega e) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                validarMaterialesAceptados(cn, e);
                int puntos = calcularPuntos(cn, e.getDetalles());
                String sql = "INSERT INTO entrega (participante_id, punto_id, fecha_entrega, puntos_otorgados, observaciones) " +
                        "VALUES (?, ?, ?, ?, ?)";
                int nuevoId;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, e.getParticipanteId());
                    ps.setInt(2, e.getPuntoId());
                    ps.setTimestamp(3, Timestamp.valueOf(e.getFechaEntrega()));
                    ps.setInt(4, puntos);
                    setTextoOpcional(ps, 5, e.getObservaciones());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        nuevoId = rs.getInt(1);
                    }
                }
                insertarDetalle(cn, nuevoId, e.getDetalles());
                ajustarPuntos(cn, e.getParticipanteId(), puntos);
                cn.commit();
                e.setEntregaId(nuevoId);
                return puntos;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    /** Actualiza la entrega, reemplaza su detalle y recalcula los puntos del participante. */
    public int actualizar(Entrega e) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                int[] anterior = obtenerPuntosAnteriores(cn, e.getEntregaId());
                validarMaterialesAceptados(cn, e);
                int puntos = calcularPuntos(cn, e.getDetalles());
                String sql = "UPDATE entrega SET participante_id=?, punto_id=?, fecha_entrega=?, puntos_otorgados=?, " +
                        "observaciones=? WHERE entrega_id=?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, e.getParticipanteId());
                    ps.setInt(2, e.getPuntoId());
                    ps.setTimestamp(3, Timestamp.valueOf(e.getFechaEntrega()));
                    ps.setInt(4, puntos);
                    setTextoOpcional(ps, 5, e.getObservaciones());
                    ps.setInt(6, e.getEntregaId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM detalle_entrega WHERE entrega_id=?")) {
                    ps.setInt(1, e.getEntregaId());
                    ps.executeUpdate();
                }
                insertarDetalle(cn, e.getEntregaId(), e.getDetalles());
                ajustarPuntos(cn, anterior[0], -anterior[1]);
                ajustarPuntos(cn, e.getParticipanteId(), puntos);
                cn.commit();
                return puntos;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    /** Elimina la entrega (el detalle se borra en cascada) y descuenta los puntos otorgados. */
    public void eliminar(int entregaId) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                int[] anterior = obtenerPuntosAnteriores(cn, entregaId);
                ajustarPuntos(cn, anterior[0], -anterior[1]);
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM entrega WHERE entrega_id=?")) {
                    ps.setInt(1, entregaId);
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    // ------------------------------------------------------------------ apoyo

    private int calcularPuntos(Connection cn, List<DetalleEntrega> detalles) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        try (PreparedStatement ps = cn.prepareStatement("SELECT puntos_por_kg FROM tipo_material WHERE material_id=?")) {
            for (DetalleEntrega d : detalles) {
                ps.setInt(1, d.getMaterialId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) total = total.add(rs.getBigDecimal(1).multiply(d.getPesoKg()));
                }
            }
        }
        return total.intValue();
    }

    private void validarMaterialesAceptados(Connection cn, Entrega e) throws SQLException {
        String sql = "SELECT tm.nombre FROM tipo_material tm WHERE tm.material_id = ? AND NOT EXISTS " +
                "(SELECT 1 FROM punto_material pm WHERE pm.punto_id = ? AND pm.material_id = tm.material_id)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (DetalleEntrega d : e.getDetalles()) {
                ps.setInt(1, d.getMaterialId());
                ps.setInt(2, e.getPuntoId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("El punto de acopio seleccionado no recibe el material: " + rs.getString(1));
                    }
                }
            }
        }
    }

    private void insertarDetalle(Connection cn, int entregaId, List<DetalleEntrega> detalles) throws SQLException {
        String sql = "INSERT INTO detalle_entrega (entrega_id, material_id, peso_kg) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (DetalleEntrega d : detalles) {
                ps.setInt(1, entregaId);
                ps.setInt(2, d.getMaterialId());
                ps.setBigDecimal(3, d.getPesoKg());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Devuelve {participante_id, puntos_otorgados} de una entrega existente. */
    private int[] obtenerPuntosAnteriores(Connection cn, int entregaId) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT participante_id, puntos_otorgados FROM entrega WHERE entrega_id=? FOR UPDATE")) {
            ps.setInt(1, entregaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("No se encontró la entrega seleccionada.");
                return new int[]{rs.getInt(1), rs.getInt(2)};
            }
        }
    }

    private void ajustarPuntos(Connection cn, int participanteId, int diferencia) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE participante SET puntos_acumulados = puntos_acumulados + ? WHERE participante_id = ?")) {
            ps.setInt(1, diferencia);
            ps.setInt(2, participanteId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new SQLException("No se pudo ajustar el saldo de puntos del participante (no puede quedar negativo "
                    + "si ya canjeó esos puntos). Detalle: " + ex.getMessage(), ex);
        }
    }

    private void setTextoOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) ps.setNull(indice, Types.VARCHAR);
        else ps.setString(indice, valor.trim());
    }
}
