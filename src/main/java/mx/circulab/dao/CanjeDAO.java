package mx.circulab.dao;

import mx.circulab.conexion.Conexion;
import mx.circulab.modelo.OpcionCombo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Canje de recompensas. Registrar un canje descuenta puntos al participante y una pieza
 * del stock de la recompensa; cancelarlo devuelve ambos. Todo dentro de transacciones.
 */
public class CanjeDAO {

    /** Filas: canje_id, fecha, participante, recompensa, puntos_usados. */
    public List<Object[]> listar(String filtro) throws SQLException {
        String sql = "SELECT c.canje_id, DATE_FORMAT(c.fecha_canje, '%Y-%m-%d %H:%i'), vp.nombre, " +
                "LOWER(vp.tipo_participante), r.nombre, c.puntos_usados " +
                "FROM canje c " +
                "INNER JOIN v_participante_nombre vp ON vp.participante_id = c.participante_id " +
                "INNER JOIN recompensa r ON r.recompensa_id = c.recompensa_id " +
                "WHERE vp.nombre LIKE ? OR r.nombre LIKE ? " +
                "ORDER BY c.fecha_canje DESC, c.canje_id DESC";
        List<Object[]> filas = new ArrayList<>();
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getInt(6)});
                }
            }
        }
        return filas;
    }

    public List<OpcionCombo> listarParticipantesConSaldo() throws SQLException {
        return opciones("SELECT participante_id, CONCAT(nombre, ' - ', puntos_acumulados, ' pts') " +
                "FROM v_participante_nombre ORDER BY nombre");
    }

    public List<OpcionCombo> listarRecompensas() throws SQLException {
        return opciones("SELECT recompensa_id, CONCAT(nombre, ' - ', costo_puntos, ' pts (stock: ', stock, ')') " +
                "FROM recompensa WHERE activa = TRUE ORDER BY costo_puntos");
    }

    /** Registra el canje y devuelve el saldo restante del participante. */
    public int registrar(int participanteId, int recompensaId) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                int saldo, costo, stock;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT puntos_acumulados, activo FROM participante WHERE participante_id=? FOR UPDATE")) {
                    ps.setInt(1, participanteId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("No se encontró el participante.");
                        if (!rs.getBoolean(2)) throw new SQLException("El participante está inactivo.");
                        saldo = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT costo_puntos, stock FROM recompensa WHERE recompensa_id=? AND activa=TRUE FOR UPDATE")) {
                    ps.setInt(1, recompensaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("La recompensa no está disponible.");
                        costo = rs.getInt(1);
                        stock = rs.getInt(2);
                    }
                }
                if (stock <= 0) throw new SQLException("La recompensa ya no tiene piezas disponibles.");
                if (saldo < costo) {
                    throw new SQLException("Saldo insuficiente: el participante tiene " + saldo
                            + (saldo == 1 ? " punto" : " puntos") + " y la recompensa cuesta " + costo + ".");
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO canje (participante_id, recompensa_id, puntos_usados) VALUES (?, ?, ?)")) {
                    ps.setInt(1, participanteId);
                    ps.setInt(2, recompensaId);
                    ps.setInt(3, costo);
                    ps.executeUpdate();
                }
                actualizar(cn, "UPDATE participante SET puntos_acumulados = puntos_acumulados - ? WHERE participante_id = ?",
                        costo, participanteId);
                actualizar(cn, "UPDATE recompensa SET stock = stock - 1 WHERE recompensa_id = ?", recompensaId);
                cn.commit();
                return saldo - costo;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    /** Cancela un canje: devuelve los puntos al participante y la pieza al stock. */
    public void cancelar(int canjeId) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                int participanteId, recompensaId, puntos;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT participante_id, recompensa_id, puntos_usados FROM canje WHERE canje_id=? FOR UPDATE")) {
                    ps.setInt(1, canjeId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("No se encontró el canje seleccionado.");
                        participanteId = rs.getInt(1);
                        recompensaId = rs.getInt(2);
                        puntos = rs.getInt(3);
                    }
                }
                actualizar(cn, "DELETE FROM canje WHERE canje_id = ?", canjeId);
                actualizar(cn, "UPDATE participante SET puntos_acumulados = puntos_acumulados + ? WHERE participante_id = ?",
                        puntos, participanteId);
                actualizar(cn, "UPDATE recompensa SET stock = stock + 1 WHERE recompensa_id = ?", recompensaId);
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    private void actualizar(Connection cn, String sql, int... valores) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) ps.setInt(i + 1, valores[i]);
            ps.executeUpdate();
        }
    }

    private List<OpcionCombo> opciones(String sql) throws SQLException {
        List<OpcionCombo> lista = new ArrayList<>();
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new OpcionCombo(rs.getInt(1), rs.getString(2)));
        }
        return lista;
    }
}
