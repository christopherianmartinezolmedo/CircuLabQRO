package mx.circulab.dao;

import mx.circulab.conexion.Conexion;
import mx.circulab.modelo.PuntoAcopio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD de la tabla punto_acopio. */
public class PuntoAcopioDAO {

    public List<PuntoAcopio> listar(String filtro) throws SQLException {
        String sql = "SELECT pa.punto_id, pa.nombre, pa.tipo_punto, pa.colonia_id, " +
                "CONCAT(c.nombre, ', ', m.nombre, ' (CP ', c.codigo_postal, ')') AS colonia, " +
                "pa.direccion, pa.latitud, pa.longitud, pa.capacidad_kg, pa.responsable, pa.activo " +
                "FROM punto_acopio pa " +
                "INNER JOIN colonia c ON c.colonia_id = pa.colonia_id " +
                "INNER JOIN municipio m ON m.municipio_id = c.municipio_id " +
                "WHERE pa.nombre LIKE ? OR m.nombre LIKE ? ORDER BY pa.punto_id";
        List<PuntoAcopio> lista = new ArrayList<>();
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PuntoAcopio p = new PuntoAcopio();
                    p.setPuntoId(rs.getInt("punto_id"));
                    p.setNombre(rs.getString("nombre"));
                    p.setTipoPunto(rs.getString("tipo_punto"));
                    p.setColoniaId(rs.getInt("colonia_id"));
                    p.setColonia(rs.getString("colonia"));
                    p.setDireccion(rs.getString("direccion"));
                    p.setLatitud(rs.getBigDecimal("latitud"));
                    p.setLongitud(rs.getBigDecimal("longitud"));
                    p.setCapacidadKg(rs.getBigDecimal("capacidad_kg"));
                    p.setResponsable(rs.getString("responsable"));
                    p.setActivo(rs.getBoolean("activo"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public void insertar(PuntoAcopio p) throws SQLException {
        String sql = "INSERT INTO punto_acopio (nombre, tipo_punto, colonia_id, direccion, latitud, longitud, " +
                "capacidad_kg, responsable, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarParametros(ps, p);
            ps.executeUpdate();
        }
    }

    public void actualizar(PuntoAcopio p) throws SQLException {
        String sql = "UPDATE punto_acopio SET nombre=?, tipo_punto=?, colonia_id=?, direccion=?, latitud=?, " +
                "longitud=?, capacidad_kg=?, responsable=?, activo=? WHERE punto_id=?";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarParametros(ps, p);
            ps.setInt(10, p.getPuntoId());
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el punto de acopio seleccionado.");
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM punto_acopio WHERE punto_id=?";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el punto de acopio seleccionado.");
        }
    }

    private void asignarParametros(PreparedStatement ps, PuntoAcopio p) throws SQLException {
        ps.setString(1, p.getNombre());
        ps.setString(2, p.getTipoPunto());
        ps.setInt(3, p.getColoniaId());
        ps.setString(4, p.getDireccion());
        ps.setBigDecimal(5, p.getLatitud());
        ps.setBigDecimal(6, p.getLongitud());
        ps.setBigDecimal(7, p.getCapacidadKg());
        if (p.getResponsable() == null || p.getResponsable().isBlank()) ps.setNull(8, Types.VARCHAR);
        else ps.setString(8, p.getResponsable());
        ps.setBoolean(9, p.isActivo());
    }
}
