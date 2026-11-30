package mx.circulab.dao;

import mx.circulab.conexion.Conexion;
import mx.circulab.modelo.FilaEstadistica;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Consultas de agregación para el panel de estadísticas. */
public class EstadisticaDAO {

    /** Indicadores generales: kg totales, entregas, participantes y recolecciones realizadas. */
    public Map<String, String> indicadores() throws SQLException {
        Map<String, String> datos = new LinkedHashMap<>();
        try (Connection cn = Conexion.obtenerConexion()) {
            datos.put("Kilogramos recuperados", valor(cn, "SELECT FORMAT(COALESCE(SUM(peso_kg),0), 1) FROM detalle_entrega"));
            datos.put("Entregas registradas", valor(cn, "SELECT COUNT(*) FROM entrega"));
            datos.put("Participantes", valor(cn, "SELECT COUNT(*) FROM participante WHERE activo = TRUE"));
            datos.put("Recolecciones realizadas", valor(cn, "SELECT COUNT(*) FROM recoleccion WHERE estado = 'REALIZADA'"));
        }
        return datos;
    }

    public List<FilaEstadistica> kgPorCategoria() throws SQLException {
        return filas("SELECT categoria, NULL, COUNT(*), SUM(total_kg) FROM v_kg_por_material " +
                "GROUP BY categoria ORDER BY SUM(total_kg) DESC");
    }

    public List<FilaEstadistica> kgPorMunicipio() throws SQLException {
        return filas("SELECT municipio, NULL, entregas, total_kg FROM v_kg_por_municipio ORDER BY total_kg DESC");
    }

    public List<FilaEstadistica> kgPorMes() throws SQLException {
        return filas("SELECT DATE_FORMAT(e.fecha_entrega, '%Y-%m'), NULL, COUNT(DISTINCT e.entrega_id), SUM(de.peso_kg) " +
                "FROM entrega e JOIN detalle_entrega de ON de.entrega_id = e.entrega_id " +
                "GROUP BY DATE_FORMAT(e.fecha_entrega, '%Y-%m') ORDER BY 1");
    }

    public List<FilaEstadistica> topParticipantes(int limite) throws SQLException {
        return filas("SELECT vp.nombre, LOWER(vp.tipo_participante), COUNT(DISTINCT e.entrega_id), SUM(de.peso_kg) " +
                "FROM v_participante_nombre vp " +
                "JOIN entrega e ON e.participante_id = vp.participante_id " +
                "JOIN detalle_entrega de ON de.entrega_id = e.entrega_id " +
                "GROUP BY vp.participante_id, vp.nombre, vp.tipo_participante " +
                "ORDER BY SUM(de.peso_kg) DESC LIMIT " + Math.max(1, limite));
    }

    private String valor(Connection cn, String sql) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "0";
        }
    }

    private List<FilaEstadistica> filas(String sql) throws SQLException {
        List<FilaEstadistica> lista = new ArrayList<>();
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BigDecimal kg = rs.getBigDecimal(4);
                lista.add(new FilaEstadistica(rs.getString(1), rs.getString(2), rs.getLong(3),
                        kg == null ? BigDecimal.ZERO : kg.setScale(2, java.math.RoundingMode.HALF_UP)));
            }
        }
        return lista;
    }
}
