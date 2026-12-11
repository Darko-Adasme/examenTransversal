package com.example.motorsur1.dao;

import com.example.motorsur1.bbdd.ConexionBD;
import com.example.motorsur1.bbdd.PersistenciaException;
import com.example.motorsur1.model.*;
import com.example.motorsur1.model.Vehiculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehiculoDAOImpl implements VehiculoDAO {

    private static final String SELECT_BASE =
            "SELECT v.*, p.nombre_completo, p.telefono " +
            "FROM vehiculo v INNER JOIN propietario p ON v.rut_propietario = p.rut ";

    @Override
    public List<Vehiculo> listar() {
        List<Vehiculo> lista = new ArrayList<>();
        String query = SELECT_BASE + "ORDER BY v.patente";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los vehículos.", e);
        }
        return lista;
    }

    @Override
    public Optional<Vehiculo> buscarPorPatente(String patente) {
        String query = SELECT_BASE + "WHERE v.patente = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, patente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el vehículo por patente.", e);
        }
        return Optional.empty();
    }

    @Override
    public void agregar(Vehiculo v) {
        String query = "INSERT INTO vehiculo (patente, tipo, marca, modelo, anio_fabricacion, kilometraje, estado, " +
                       "rut_propietario, cantidad_puertas, combustible, cilindrada, tipo_uso, capacidad_carga, cantidad_ejes) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, v.getPatente());
            ps.setString(2, tipoABaseDatos(v.getTipo()));
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAnioFabricacion());
            ps.setInt(6, v.getKilometraje());
            ps.setString(7, estadoABaseDatos(v.getEstado()));
            ps.setString(8, v.getPropietario().getRut());
            setEspecificos(ps, v, 9);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el vehículo.", e);
        }
    }

    @Override
    public boolean modificar(Vehiculo v) {
        String query = "UPDATE vehiculo SET marca = ?, modelo = ?, anio_fabricacion = ?, kilometraje = ?, " +
                       "estado = ?, rut_propietario = ?, cantidad_puertas = ?, combustible = ?, " +
                       "cilindrada = ?, tipo_uso = ?, capacidad_carga = ?, cantidad_ejes = ? " +
                       "WHERE patente = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getAnioFabricacion());
            ps.setInt(4, v.getKilometraje());
            ps.setString(5, estadoABaseDatos(v.getEstado()));
            ps.setString(6, v.getPropietario().getRut());
            setEspecificos(ps, v, 7);
            ps.setString(13, v.getPatente());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al modificar el vehículo.", e);
        }
    }

    @Override
    public boolean eliminar(String patente) {
        String query = "DELETE FROM vehiculo WHERE patente = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, patente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el vehículo.", e);
        }
    }

    @Override
    public int contarPorPropietario(String rutPropietario) {
        String query = "SELECT COUNT(*) FROM vehiculo WHERE rut_propietario = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, rutPropietario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar vehículos del propietario.", e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipo) {
        String query = "SELECT COUNT(*) FROM vehiculo WHERE tipo = ? AND estado <> 'ENTREGADO'";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, tipoABaseDatos(tipo));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar vehículos activos por tipo.", e);
        }
    }

    private void setEspecificos(PreparedStatement ps, Vehiculo v, int startIdx) throws SQLException {
        if (v instanceof Auto a) {
            ps.setInt(startIdx, a.getCantidadPuertas());
            ps.setString(startIdx + 1, a.getCombustible());
            ps.setNull(startIdx + 2, Types.INTEGER);
            ps.setNull(startIdx + 3, Types.VARCHAR);
            ps.setNull(startIdx + 4, Types.DECIMAL);
            ps.setNull(startIdx + 5, Types.INTEGER);
        } else if (v instanceof Motocicleta m) {
            ps.setNull(startIdx, Types.INTEGER);
            ps.setNull(startIdx + 1, Types.VARCHAR);
            ps.setInt(startIdx + 2, m.getCilindrada());
            ps.setString(startIdx + 3, m.getTipoUso());
            ps.setNull(startIdx + 4, Types.DECIMAL);
            ps.setNull(startIdx + 5, Types.INTEGER);
        } else if (v instanceof Camion c) {
            ps.setNull(startIdx, Types.INTEGER);
            ps.setNull(startIdx + 1, Types.VARCHAR);
            ps.setNull(startIdx + 2, Types.INTEGER);
            ps.setNull(startIdx + 3, Types.VARCHAR);
            ps.setDouble(startIdx + 4, c.getCapacidadCarga());
            ps.setInt(startIdx + 5, c.getCantidadEjes());
        }
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        Propietario prop = new Propietario(
                rs.getString("rut_propietario"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String patente = rs.getString("patente");
        String tipoBD = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        int km = rs.getInt("kilometraje");
        String estado = estadoDesdeBaseDatos(rs.getString("estado"));

        return switch (tipoBD) {
            case "AUTO" -> new Auto(patente, marca, modelo, anio, km, estado, prop,
                    rs.getInt("cantidad_puertas"), rs.getString("combustible"));
            case "MOTOCICLETA" -> new Motocicleta(patente, marca, modelo, anio, km, estado, prop,
                    rs.getInt("cilindrada"), rs.getString("tipo_uso"));
            case "CAMION" -> new Camion(patente, marca, modelo, anio, km, estado, prop,
                    rs.getDouble("capacidad_carga"), rs.getInt("cantidad_ejes"));
            default -> throw new SQLException("Tipo de vehículo desconocido: " + tipoBD);
        };
    }

    private String tipoABaseDatos(String tipo) {
        if ("Camión".equalsIgnoreCase(tipo) || "CAMION".equalsIgnoreCase(tipo)) {
            return "CAMION";
        }
        return tipo.toUpperCase();
    }

    private String estadoABaseDatos(String estado) {
        return switch (estado) {
            case "Recibido" -> "RECIBIDO";
            case "En reparación" -> "EN_REPARACION";
            case "Listo" -> "LISTO";
            case "Entregado" -> "ENTREGADO";
            default -> estado.toUpperCase();
        };
    }

    private String estadoDesdeBaseDatos(String estadoBD) {
        return switch (estadoBD) {
            case "RECIBIDO" -> "Recibido";
            case "EN_REPARACION" -> "En reparación";
            case "LISTO" -> "Listo";
            case "ENTREGADO" -> "Entregado";
            default -> estadoBD;
        };
    }
}
