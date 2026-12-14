package cl.duoc.vetgarrasybigotes.dao;

import cl.duoc.vetgarrasybigotes.model.Mascota;
import cl.duoc.vetgarrasybigotes.conexion.ConexionBD;
import cl.duoc.vetgarrasybigotes.model.Perro;
import cl.duoc.vetgarrasybigotes.model.Gato;
import cl.duoc.vetgarrasybigotes.model.Propietario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class MascotaDAOMySQL implements MascotaDAO{

    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {

        String sql = "SELECT m.id, m.id_tipo, m.nombre, " +
                "m.peso, m.vacunas_al_dia, m.consulta_agendada, " +
                "p.id AS id_propietario, " +
                "p.nombre AS nombre_propietario, " +
                "p.rut, p.telefono " +
                "FROM mascota m " +
                "INNER JOIN tipo_mascota t " +
                "ON m.id_tipo = t.id_tipo " +
                "INNER JOIN propietario p " +
                "ON m.id_propietario = p.id " +
                "ORDER BY m.id";
        List<Mascota> mascotas = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while (rs.next()){

                int tipo = rs.getInt("id_tipo");

                Propietario propietario = new Propietario(
                        rs.getInt("id_propietario"),
                        rs.getString("nombre_propietario"),
                        rs.getString("rut"),
                        rs.getString("telefono")
                );

                Mascota mascota;

                if (tipo == 1){

                    mascota = new Perro(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("peso"),
                            propietario,
                            rs.getBoolean("vacunas_al_dia"),
                            rs.getBoolean("consulta_agendada")
                    );

                }else if (tipo ==2){

                    mascota = new Gato(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getDouble("peso"),
                            propietario,
                            rs.getBoolean("vacunas_al_dia"),
                            rs.getBoolean("consulta_agendada")

                    );

                }else {
                    throw new PersistenciaException(
                            "Tipo de mascota no valida o desconocida " + tipo);
                }

                mascotas.add(mascota);
            }
            return  mascotas;

        }catch (SQLException | IllegalArgumentException e){
            throw new PersistenciaException(
                    "No fue posible consultar las mascotas: "
                            + e.getMessage(), e);

        }

    }
    private void cargarParameters(PreparedStatement ps, Mascota m)
            throws SQLException {

        if (m instanceof Perro perro) {
            ps.setInt(1, 1);

        } else if (m instanceof Gato gato) {
            ps.setInt(1, 2);

        } else {
            throw new SQLException("Tipo de mascota no soportado");
        }

        ps.setString(2, m.getNombre());
        ps.setDouble(3, m.getPeso());
        ps.setInt(4, m.getPropietario().getId());
        ps.setBoolean(5, m.isVacunasAlDia());
        ps.setBoolean(6, m.isConsultaAgendada());
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        String sql = "INSERT INTO mascota " +
                "(id_tipo, nombre, peso, id_propietario, " +
                "vacunas_al_dia, consulta_agendada) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            cargarParameters(ps, mascota);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    mascota.setId(claves.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible insertar la mascota: "
                            + e.getMessage(), e);
        }

    }

    @Override
    public Mascota buscar(int id) throws PersistenciaException {
        String sql = "SELECT m.id, m.id_tipo, m.nombre, " +
                "m.peso, m.vacunas_al_dia, m.consulta_agendada, " +
                "p.id AS id_propietario, " +
                "p.nombre AS nombre_propietario, " +
                "p.rut, p.telefono " +
                "FROM mascota m " +
                "INNER JOIN tipo_mascota t " +
                "ON m.id_tipo = t.id_tipo " +
                "INNER JOIN propietario p " +
                "ON m.id_propietario = p.id " +
                "WHERE m.id = ?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int tipo = rs.getInt("id_tipo");

                    Propietario propietario = new Propietario(
                            rs.getInt("id_propietario"),
                            rs.getString("nombre_propietario"),
                            rs.getString("rut"),
                            rs.getString("telefono")
                    );

                    Mascota mascota;

                    if (tipo == 1) {
                        mascota = new Perro(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getDouble("peso"),
                                propietario,
                                rs.getBoolean("vacunas_al_dia"),
                                rs.getBoolean("consulta_agendada")
                        );

                    } else if (tipo == 2) {
                        mascota = new Gato(
                                rs.getInt("id"),
                                rs.getString("nombre"),
                                rs.getDouble("peso"),
                                propietario,
                                rs.getBoolean("vacunas_al_dia"),
                                rs.getBoolean("consulta_agendada")
                        );

                    } else {
                        throw new PersistenciaException(
                                "Tipo de mascota no soportado: " + tipo);
                    }

                    return mascota;
                }
            }

            return null;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No fue posible buscar la mascota: "
                            + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        if (mascota.getId() <= 0) {
            throw new PersistenciaException(
                    "Identificador invalido para actualizar");
        }

        String sql = "UPDATE mascota SET " +
                "id_tipo=?, nombre=?, peso=?, " +
                "id_propietario=?, vacunas_al_dia=?, " +
                "consulta_agendada=? " +
                "WHERE id=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            cargarParameters(ps, mascota);
            ps.setInt(7, mascota.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar la mascota: "
                            + e.getMessage(), e);
        }

    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException(
                    "Identificador invalido para eliminar.");
        }

        String sql = "DELETE FROM mascota WHERE id=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible eliminar la mascota: "
                            + e.getMessage(), e);
        }

    }
    @Override
    public List<Propietario> obtenerPropietarios()
            throws PersistenciaException {

        String sql = "SELECT id, nombre, rut, telefono "
                + "FROM propietario ORDER BY nombre";

        List<Propietario> propietarios = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Propietario propietario = new Propietario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("rut"),
                        rs.getString("telefono")
                );

                propietarios.add(propietario);
            }

            return propietarios;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al obtener los propietarios.", e);
        }
    }
    @Override
    public void insertarPropietario(Propietario propietario)
            throws PersistenciaException {

        String sql = "INSERT INTO propietario "
                + "(nombre, rut, telefono) VALUES (?, ?, ?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, propietario.getNombre());
            ps.setString(2, propietario.getRut());
            ps.setString(3, propietario.getTelefono());

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (claves.next()) {
                    propietario.setId(claves.getInt(1));
                }
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException(
                        "El RUT del propietario ya está registrado.", e);
            }

            throw new PersistenciaException(
                    "Error al registrar el propietario.", e);
        }
    }
}
