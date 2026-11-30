package mx.circulab.dao;

import mx.circulab.conexion.Conexion;
import mx.circulab.modelo.Participante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de participantes. Implementa la especialización del EER:
 * cada operación escribe en el supertipo (participante) y en la tabla del subtipo
 * (ciudadano, escuela o empresa) dentro de una misma transacción.
 */
public class ParticipanteDAO {

    public List<Participante> listar(String filtro, String tipo) throws SQLException {
        String sql = "SELECT p.participante_id, p.tipo_participante, p.correo, p.telefono, p.colonia_id, " +
                "CONCAT(c.nombre, ', ', m.nombre, ' (CP ', c.codigo_postal, ')') AS colonia, p.calle_numero, " +
                "p.puntos_acumulados, p.activo, " +
                "ci.nombre AS ci_nombre, ci.apellido_paterno, ci.apellido_materno, ci.fecha_nacimiento, " +
                "es.nombre AS es_nombre, es.clave_cct, es.nivel_educativo, es.numero_alumnos, " +
                "em.razon_social, em.rfc, em.giro, em.numero_empleados " +
                "FROM participante p " +
                "INNER JOIN colonia c ON c.colonia_id = p.colonia_id " +
                "INNER JOIN municipio m ON m.municipio_id = c.municipio_id " +
                "LEFT JOIN ciudadano ci ON ci.participante_id = p.participante_id " +
                "LEFT JOIN escuela es ON es.participante_id = p.participante_id " +
                "LEFT JOIN empresa em ON em.participante_id = p.participante_id " +
                "WHERE (? = 'TODOS' OR p.tipo_participante = ?) " +
                "AND (COALESCE(CONCAT(ci.nombre, ' ', ci.apellido_paterno), es.nombre, em.razon_social) LIKE ? " +
                "     OR p.correo LIKE ?) " +
                "ORDER BY p.participante_id";
        List<Participante> lista = new ArrayList<>();
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            ps.setString(2, tipo);
            ps.setString(3, patron);
            ps.setString(4, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Participante p = new Participante();
                    p.setParticipanteId(rs.getInt("participante_id"));
                    p.setTipoParticipante(rs.getString("tipo_participante"));
                    p.setCorreo(rs.getString("correo"));
                    p.setTelefono(rs.getString("telefono"));
                    p.setColoniaId(rs.getInt("colonia_id"));
                    p.setColonia(rs.getString("colonia"));
                    p.setCalleNumero(rs.getString("calle_numero"));
                    p.setPuntosAcumulados(rs.getInt("puntos_acumulados"));
                    p.setActivo(rs.getBoolean("activo"));
                    switch (p.getTipoParticipante()) {
                        case "CIUDADANO" -> {
                            p.setNombre(rs.getString("ci_nombre"));
                            p.setApellidoPaterno(rs.getString("apellido_paterno"));
                            p.setApellidoMaterno(rs.getString("apellido_materno"));
                            Date f = rs.getDate("fecha_nacimiento");
                            p.setFechaNacimiento(f == null ? null : f.toLocalDate());
                        }
                        case "ESCUELA" -> {
                            p.setNombre(rs.getString("es_nombre"));
                            p.setClaveCct(rs.getString("clave_cct"));
                            p.setNivelEducativo(rs.getString("nivel_educativo"));
                            p.setCantidad((Integer) rs.getObject("numero_alumnos"));
                        }
                        default -> {
                            p.setNombre(rs.getString("razon_social"));
                            p.setRfc(rs.getString("rfc"));
                            p.setGiro(rs.getString("giro"));
                            p.setCantidad((Integer) rs.getObject("numero_empleados"));
                        }
                    }
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public void insertar(Participante p) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO participante (tipo_participante, correo, telefono, colonia_id, calle_numero, activo) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p.getTipoParticipante());
                    asignarComunes(ps, p, 2);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        p.setParticipanteId(rs.getInt(1));
                    }
                }
                insertarSubtipo(cn, p);
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw traducir(ex);
            }
        }
    }

    public void actualizar(Participante p) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion()) {
            cn.setAutoCommit(false);
            try {
                String anterior;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT tipo_participante FROM participante WHERE participante_id=? FOR UPDATE")) {
                    ps.setInt(1, p.getParticipanteId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("No se encontró el participante seleccionado.");
                        anterior = rs.getString(1);
                    }
                }
                String sql = "UPDATE participante SET tipo_participante=?, correo=?, telefono=?, colonia_id=?, " +
                        "calle_numero=?, activo=? WHERE participante_id=?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, p.getTipoParticipante());
                    asignarComunes(ps, p, 2);
                    ps.setInt(7, p.getParticipanteId());
                    ps.executeUpdate();
                }
                // Especialización disjunta: se elimina el registro del subtipo anterior y se escribe el actual.
                try (PreparedStatement ps = cn.prepareStatement(
                        "DELETE FROM " + tablaSubtipo(anterior) + " WHERE participante_id=?")) {
                    ps.setInt(1, p.getParticipanteId());
                    ps.executeUpdate();
                }
                insertarSubtipo(cn, p);
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw traducir(ex);
            }
        }
    }

    public void eliminar(int participanteId) throws SQLException {
        try (Connection cn = Conexion.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM participante WHERE participante_id=?")) {
            ps.setInt(1, participanteId);
            if (ps.executeUpdate() == 0) throw new SQLException("No se encontró el participante seleccionado.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new SQLException("El participante tiene entregas o canjes registrados, por lo que no puede "
                    + "eliminarse sin perder su historial. Desmarca la casilla «Activo» para darlo de baja.", ex);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private void asignarComunes(PreparedStatement ps, Participante p, int desde) throws SQLException {
        ps.setString(desde, p.getCorreo());
        texto(ps, desde + 1, p.getTelefono());
        ps.setInt(desde + 2, p.getColoniaId());
        texto(ps, desde + 3, p.getCalleNumero());
        ps.setBoolean(desde + 4, p.isActivo());
    }

    private void insertarSubtipo(Connection cn, Participante p) throws SQLException {
        String sql = switch (p.getTipoParticipante()) {
            case "CIUDADANO" -> "INSERT INTO ciudadano (participante_id, nombre, apellido_paterno, apellido_materno, " +
                    "fecha_nacimiento) VALUES (?, ?, ?, ?, ?)";
            case "ESCUELA" -> "INSERT INTO escuela (participante_id, nombre, clave_cct, nivel_educativo, numero_alumnos) " +
                    "VALUES (?, ?, ?, ?, ?)";
            default -> "INSERT INTO empresa (participante_id, razon_social, rfc, giro, numero_empleados) " +
                    "VALUES (?, ?, ?, ?, ?)";
        };
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getParticipanteId());
            ps.setString(2, p.getNombre());
            switch (p.getTipoParticipante()) {
                case "CIUDADANO" -> {
                    ps.setString(3, p.getApellidoPaterno());
                    texto(ps, 4, p.getApellidoMaterno());
                    if (p.getFechaNacimiento() == null) ps.setNull(5, Types.DATE);
                    else ps.setDate(5, Date.valueOf(p.getFechaNacimiento()));
                }
                case "ESCUELA" -> {
                    ps.setString(3, p.getClaveCct());
                    ps.setString(4, p.getNivelEducativo());
                    entero(ps, 5, p.getCantidad());
                }
                default -> {
                    ps.setString(3, p.getRfc());
                    ps.setString(4, p.getGiro());
                    entero(ps, 5, p.getCantidad());
                }
            }
            ps.executeUpdate();
        }
    }

    private String tablaSubtipo(String tipo) {
        return switch (tipo) {
            case "CIUDADANO" -> "ciudadano";
            case "ESCUELA" -> "escuela";
            default -> "empresa";
        };
    }

    private SQLException traducir(SQLException ex) {
        String m = ex.getMessage() == null ? "" : ex.getMessage();
        if (m.contains("uq_participante_correo")) return new SQLException("Ya existe un participante con ese correo.", ex);
        if (m.contains("uq_escuela_cct")) return new SQLException("Ya existe una escuela con esa clave CCT.", ex);
        if (m.contains("uq_empresa_rfc")) return new SQLException("Ya existe una empresa con ese RFC.", ex);
        return ex;
    }

    private void texto(PreparedStatement ps, int i, String v) throws SQLException {
        if (v == null || v.isBlank()) ps.setNull(i, Types.VARCHAR);
        else ps.setString(i, v.trim());
    }

    private void entero(PreparedStatement ps, int i, Integer v) throws SQLException {
        if (v == null) ps.setNull(i, Types.INTEGER);
        else ps.setInt(i, v);
    }
}
