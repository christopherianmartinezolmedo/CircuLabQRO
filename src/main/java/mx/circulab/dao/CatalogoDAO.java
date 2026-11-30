package mx.circulab.dao;

import mx.circulab.conexion.Conexion;
import mx.circulab.modelo.OpcionCombo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Consultas de catálogos que alimentan las listas desplegables. */
public class CatalogoDAO {

    public List<OpcionCombo> listarColonias() throws SQLException {
        return listarOpciones("SELECT c.colonia_id, CONCAT(c.nombre, ', ', m.nombre, ' (CP ', c.codigo_postal, ')') " +
                "FROM colonia c JOIN municipio m ON m.municipio_id = c.municipio_id ORDER BY m.nombre, c.nombre");
    }

    public List<OpcionCombo> listarParticipantes() throws SQLException {
        return listarOpciones("SELECT participante_id, CONCAT(nombre, ' (', LOWER(tipo_participante), ')') " +
                "FROM v_participante_nombre ORDER BY nombre");
    }

    public List<OpcionCombo> listarPuntosActivos() throws SQLException {
        return listarOpciones("SELECT punto_id, nombre FROM punto_acopio WHERE activo = TRUE ORDER BY nombre");
    }

    public List<OpcionCombo> listarMateriales() throws SQLException {
        return listarOpciones("SELECT tm.material_id, CONCAT(tm.nombre, ' - ', cm.nombre) " +
                "FROM tipo_material tm JOIN categoria_material cm ON cm.categoria_id = tm.categoria_id " +
                "ORDER BY cm.nombre, tm.nombre");
    }

    private List<OpcionCombo> listarOpciones(String sql) throws SQLException {
        List<OpcionCombo> lista = new ArrayList<>();
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new OpcionCombo(rs.getInt(1), rs.getString(2)));
        }
        return lista;
    }
}
