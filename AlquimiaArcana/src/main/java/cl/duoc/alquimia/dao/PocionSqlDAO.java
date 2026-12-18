package cl.duoc.alquimia.dao;

import cl.duoc.alquimia.conexion.ConexionBD;
import cl.duoc.alquimia.model.Pocion;
import cl.duoc.alquimia.model.PocionMana;
import cl.duoc.alquimia.model.PocionVida;
import cl.duoc.alquimia.model.Productor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Implementación sobre el esquema en 3FN: tipo_pocion, productor, pocion, pocion_vida y pocion_mana. */
public class PocionSqlDAO implements PocionDAO {

    private static final int TIPO_VIDA = 1;
    private static final int TIPO_MANA = 2;

    private static final String SQL_LEER =
            "SELECT p.id, p.id_tipo, p.productor_id, p.cantidad, p.tamanio, p.calidad, "
            + "p.botella_reutilizable, pr.nombre, v.vida_restaurada, v.recuperacion_inmediata, "
            + "m.mana_restaurado, m.potenciacion_magica "
            + "FROM pocion p "
            + "JOIN productor pr ON p.productor_id = pr.id "
            + "LEFT JOIN pocion_vida v ON p.id = v.pocion_id "
            + "LEFT JOIN pocion_mana m ON p.id = m.pocion_id "
            + "ORDER BY p.id";

    private static final String SQL_BUSCAR_PRODUCTOR =
            "SELECT id, nombre FROM productor WHERE nombre = ?";

    private static final String SQL_INSERTAR_PRODUCTOR =
            "INSERT INTO productor (nombre) VALUES (?)";

    private static final String SQL_INSERTAR_BASE =
            "INSERT INTO pocion (id_tipo, productor_id, cantidad, tamanio, calidad, botella_reutilizable) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERTAR_VIDA =
            "INSERT INTO pocion_vida (pocion_id, vida_restaurada, recuperacion_inmediata) "
            + "VALUES (?, ?, ?)";

    private static final String SQL_INSERTAR_MANA =
            "INSERT INTO pocion_mana (pocion_id, mana_restaurado, potenciacion_magica) "
            + "VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_BASE =
            "UPDATE pocion SET id_tipo = ?, productor_id = ?, cantidad = ?, tamanio = ?, "
            + "calidad = ?, botella_reutilizable = ? WHERE id = ?";

    private static final String SQL_ELIMINAR_VIDA =
            "DELETE FROM pocion_vida WHERE pocion_id = ?";

    private static final String SQL_ELIMINAR_MANA =
            "DELETE FROM pocion_mana WHERE pocion_id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM pocion WHERE id = ?";

    @Override
    public List<Pocion> obtenerTodos() throws PersistenciaException {
        List<Pocion> pociones = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LEER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pociones.add(mapear(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener las pociones.", e);
        }
        return pociones;
    }

    @Override
    public void insertar(Pocion pocion) throws PersistenciaException {
        if (pocion.getId() != 0) {
            throw new PersistenciaException("No fue posible registrar la poción.");
        }
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = insertarBase(con, pocion);
                Pocion.generarCodigo(id);
                insertarDetalle(con, id, pocion);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la poción.", e);
        }
    }

    @Override
    public void actualizar(Pocion pocion) throws PersistenciaException {
        if (pocion.getId() <= 0) {
            throw new PersistenciaException("No fue posible actualizar la poción.");
        }
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                actualizarBase(con, pocion);
                eliminarDetalle(con, pocion.getId());
                insertarDetalle(con, pocion.getId(), pocion);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(con, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la poción.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String error = "No fue posible eliminar la poción.";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(error);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(error, e);
        }
    }

    private int insertarBase(Connection con, Pocion pocion) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_BASE, new String[] {"id"})) {
            Productor productor = obtenerProductor(con, pocion.getProductor().getNombre());
            asignarDatosBase(ps, pocion, productor.getId());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base no devolvió el id generado.");
                }
                return claves.getInt(1);
            }
        }
    }

    private void actualizarBase(Connection con, Pocion pocion) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_BASE)) {
            Productor productor = obtenerProductor(con, pocion.getProductor().getNombre());
            asignarDatosBase(ps, pocion, productor.getId());
            ps.setInt(7, pocion.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existe la poción con id " + pocion.getId());
            }
        }
    }

    private void asignarDatosBase(PreparedStatement ps, Pocion pocion, int productorId)
            throws SQLException {
        ps.setInt(1, pocion instanceof PocionVida ? TIPO_VIDA : TIPO_MANA);
        ps.setInt(2, productorId);
        ps.setInt(3, pocion.getCantidad());
        ps.setInt(4, pocion.getTamanio());
        ps.setString(5, pocion.getCalidad());
        ps.setBoolean(6, pocion.tieneBotellaReutilizable());
    }

    private Productor obtenerProductor(Connection con, String nombre) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_BUSCAR_PRODUCTOR)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Productor(rs.getInt("id"), rs.getString("nombre"));
                }
            }
        }
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_PRODUCTOR, new String[] {"id"})) {
            ps.setString(1, nombre);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("La base no devolvió el id generado.");
                }
                return new Productor(claves.getInt(1), nombre);
            }
        }
    }

    private void insertarDetalle(Connection con, int id, Pocion pocion) throws SQLException {
        if (pocion instanceof PocionVida vida) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_VIDA)) {
                ps.setInt(1, id);
                ps.setInt(2, vida.getVidaRestaurada());
                ps.setBoolean(3, vida.isRecuperacionInmediata());
                ps.executeUpdate();
            }
        } else if (pocion instanceof PocionMana mana) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_MANA)) {
                ps.setInt(1, id);
                ps.setInt(2, mana.getManaRestaurado());
                ps.setBoolean(3, mana.isPotenciacionMagica());
                ps.executeUpdate();
            }
        }
    }

    private void eliminarDetalle(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR_VIDA)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR_MANA)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void rollback(Connection con, Exception e) {
        try {
            con.rollback();
        } catch (SQLException rollbackError) {
            e.addSuppressed(rollbackError);
        }
    }

    private Pocion mapear(ResultSet rs) throws SQLException {
        Productor productor = new Productor(rs.getInt("productor_id"), rs.getString("nombre"));
        int id = rs.getInt("id");
        int cantidad = rs.getInt("cantidad");
        int tamanio = rs.getInt("tamanio");
        String calidad = rs.getString("calidad");
        Pocion pocion;
        if (rs.getInt("id_tipo") == TIPO_VIDA) {
            pocion = new PocionVida(id, productor, cantidad, tamanio, calidad,
                    rs.getInt("vida_restaurada"), rs.getBoolean("recuperacion_inmediata"));
        } else {
            pocion = new PocionMana(id, productor, cantidad, tamanio, calidad,
                    rs.getInt("mana_restaurado"), rs.getBoolean("potenciacion_magica"));
        }
        if (rs.getBoolean("botella_reutilizable")) {
            pocion.activarBotellaReutilizable();
        }
        return pocion;
    }
}
