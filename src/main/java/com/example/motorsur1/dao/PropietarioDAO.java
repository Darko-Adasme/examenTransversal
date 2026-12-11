package com.example.motorsur1.dao;


import com.example.motorsur1.model.Propietario;

import java.util.List;
import java.util.Optional;

public interface PropietarioDAO {
    List<Propietario> listar();
    Optional<Propietario> buscarPorRut(String rut);
    void agregar(Propietario propietario);
    boolean modificar(Propietario propietario);
}