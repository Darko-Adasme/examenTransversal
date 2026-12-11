package com.example.motorsur1.dao;

import com.example.motorsur1.bbdd.ConexionBD;
import com.example.motorsur1.bbdd.PersistenciaException;
import com.example.motorsur1.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PropietarioDAOImpl implements PropietarioDAO {

    @Override
    public List<Propietario> listar() {
        List<Propietario> lista = new ArrayList<>();
        String query = "SELECT rut, nombre_completo, telefono FROM propietario ORDER BY nombre_completo";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los propietarios.", e);
        }
        return lista;
    }

    @Override
    public Optional<Propietario> buscarPorRut(String rut) {
        String query = "SELECT rut, nombre_completo, telefono FROM propietario WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el propietario por RUT.", e);
        }
        return Optional.empty();
    }

    @Override
    public void agregar(Propietario p) {
        String query = "INSERT INTO propietario (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombreCompleto());
            ps.setString(3, p.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el propietario.", e);
        }
    }

    @Override
    public boolean modificar(Propietario p) {
        String query = "UPDATE propietario SET nombre_completo = ?, telefono = ? WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, p.getNombreCompleto());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getRut());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al modificar el propietario.", e);
        }
    }

    private Propietario mapear(ResultSet rs) throws SQLException {
        return new Propietario(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}