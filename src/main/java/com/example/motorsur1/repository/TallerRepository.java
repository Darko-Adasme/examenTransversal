package com.example.motorsur1.repository;

import com.example.motorsur1.dao.PropietarioDAO;
import com.example.motorsur1.dao.PropietarioDAOImpl;
import com.example.motorsur1.dao.VehiculoDAO;
import com.example.motorsur1.dao.VehiculoDAOImpl;
import com.example.motorsur1.model.Propietario;
import com.example.motorsur1.model.Vehiculo;

import java.util.List;
import java.util.Optional;

public class TallerRepository {

    private final VehiculoDAO vehiculoDAO;
    private final PropietarioDAO propietarioDAO;

    public TallerRepository() {
        this.vehiculoDAO = new VehiculoDAOImpl();
        this.propietarioDAO = new PropietarioDAOImpl();
    }

    public List<Propietario> obtenerTodosPropietarios() {
        return propietarioDAO.listar();
    }

    public Optional<Propietario> obtenerPropietarioPorRut(String rut) {
        return propietarioDAO.buscarPorRut(rut);
    }

    public void guardarPropietario(Propietario propietario) {
        propietarioDAO.agregar(propietario);
    }

    public List<Vehiculo> obtenerTodosVehiculos() {
        return vehiculoDAO.listar();
    }

    public Optional<Vehiculo> obtenerVehiculoPorPatente(String patente) {
        return vehiculoDAO.buscarPorPatente(patente);
    }

    public void guardarVehiculo(Vehiculo vehiculo) {
        vehiculoDAO.agregar(vehiculo);
    }

    public boolean actualizarVehiculo(Vehiculo vehiculo) {
        return vehiculoDAO.modificar(vehiculo);
    }

    public boolean eliminarVehiculo(String patente) {
        return vehiculoDAO.eliminar(patente);
    }

    public int contarVehiculosDePropietario(String rutPropietario) {
        return vehiculoDAO.contarPorPropietario(rutPropietario);
    }

    public int contarVehiculosActivosPorTipo(String tipo) {
        return vehiculoDAO.contarActivosPorTipo(tipo);
    }
}
