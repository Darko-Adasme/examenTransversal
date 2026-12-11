package com.example.motorsur1.dao;

import cl.duoc.motorsur.model.Vehiculo;
import java.util.List;
import java.util.Optional;

public interface VehiculoDAO {
    List<Vehiculo> listar();
    Optional<Vehiculo> buscarPorPatente(String patente);
    void agregar(Vehiculo vehiculo);
    boolean modificar(Vehiculo vehiculo);
    boolean eliminar(String patente);
    int contarPorPropietario(String rutPropietario);
    int contarActivosPorTipo(String tipo);
}
