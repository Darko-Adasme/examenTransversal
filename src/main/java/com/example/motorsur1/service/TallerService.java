package com.example.motorsur1.service;

import com.example.motorsur1.exception.NegocioException;
import com.example.motorsur1.model.*;
import com.example.motorsur1.repository.TallerRepository;

import java.time.Year;
import java.util.List;
import java.util.Optional;

public class TallerService {

    private static final int MAX_ACTIVOS_POR_TIPO = 5;
    private final TallerRepository repository;

    public TallerService() {
        this.repository = new TallerRepository();
    }

    public List<Propietario> listarPropietarios() {
        return repository.obtenerTodosPropietarios();
    }

    public List<Vehiculo> listarVehiculos() {
        List<Vehiculo> vehiculos = repository.obtenerTodosVehiculos();
        for (Vehiculo v : vehiculos) {
            int cantidad = repository.contarVehiculosDePropietario(v.getPropietario().getRut());
            v.setDescuentoAplicado(cantidad > 1);
        }
        return vehiculos;
    }

    public void registrarVehiculo(Vehiculo vehiculo, boolean esNuevoPropietario) throws NegocioException {
        if (vehiculo == null) {
            throw new NegocioException("Datos del vehículo no válidos.");
        }

        validarPatente(vehiculo.getPatente(), vehiculo.getTipo());
        if (repository.obtenerVehiculoPorPatente(vehiculo.getPatente()).isPresent()) {
            throw new NegocioException("Ya existe un vehículo registrado con la patente " + vehiculo.getPatente() + ".");
        }

        if (repository.contarVehiculosActivosPorTipo(vehiculo.getTipo()) >= MAX_ACTIVOS_POR_TIPO) {
            throw new NegocioException("Se alcanzó el límite máximo de " + MAX_ACTIVOS_POR_TIPO +
                    " vehículos activos para el tipo " + vehiculo.getTipo() + ".");
        }

        validarDatosComunes(vehiculo);
        validarDatosEspecificos(vehiculo);

        Propietario prop = vehiculo.getPropietario();
        if (prop == null) {
            throw new NegocioException("Debe seleccionar o registrar un propietario.");
        }

        if (esNuevoPropietario) {
            validarPropietario(prop);
            Optional<Propietario> existente = repository.obtenerPropietarioPorRut(prop.getRut());
            if (existente.isPresent()) {
                throw new NegocioException("Ya existe un propietario registrado con el RUT " + prop.getRut() + ".");
            }
            repository.guardarPropietario(prop);
        }

        repository.guardarVehiculo(vehiculo);
    }

    public void actualizarVehiculo(Vehiculo vehiculo) throws NegocioException {
        if (vehiculo == null) {
            throw new NegocioException("Datos del vehículo no válidos.");
        }

        Vehiculo actual = repository.obtenerVehiculoPorPatente(vehiculo.getPatente())
                .orElseThrow(() -> new NegocioException("No se encontró el vehículo con patente " + vehiculo.getPatente() + "."));

        if ("Entregado".equalsIgnoreCase(actual.getEstado())) {
            throw new NegocioException("Un vehículo en estado Entregado no puede ser modificado.");
        }

        validarDatosComunes(vehiculo);
        validarDatosEspecificos(vehiculo);

        if (vehiculo.getPropietario() == null) {
            throw new NegocioException("El vehículo debe tener un propietario asignado.");
        }

        if (!repository.actualizarVehiculo(vehiculo)) {
            throw new NegocioException("No se pudo actualizar el vehículo en la base de datos.");
        }
    }

    public void eliminarVehiculo(Vehiculo vehiculo) throws NegocioException {
        if (vehiculo == null) {
            throw new NegocioException("Debe seleccionar un vehículo para eliminar.");
        }
        if ("En reparación".equalsIgnoreCase(vehiculo.getEstado())) {
            throw new NegocioException("No se puede eliminar un vehículo que se encuentra En reparación.");
        }
        if (!repository.eliminarVehiculo(vehiculo.getPatente())) {
            throw new NegocioException("No se pudo eliminar el vehículo seleccionado.");
        }
    }

    private void validarPatente(String patente, String tipo) throws NegocioException {
        if (patente == null || patente.isEmpty()) {
            throw new NegocioException("La patente es obligatoria.");
        }

        if ("Motocicleta".equals(tipo)) {
            if (patente.length() != 5 || !soloLetras(patente.substring(0, 3)) || !soloNumeros(patente.substring(3, 5))) {
                throw new NegocioException("Patente de motocicleta inválida. Debe tener 3 letras y 2 números (Ej: BCD12).");
            }
        } else {
            boolean formatoNuevo = patente.length() == 6
                    && soloLetras(patente.substring(0, 4))
                    && soloNumeros(patente.substring(4, 6));
            boolean formatoAntiguo = patente.length() == 6
                    && soloLetras(patente.substring(0, 2))
                    && soloNumeros(patente.substring(2, 6));

            if (!formatoNuevo && !formatoAntiguo) {
                throw new NegocioException("Formato de patente inválido. Ejemplos válidos: BCDF12 o AB1234.");
            }
        }
    }

    private boolean soloLetras(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isLetter(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean soloNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private void validarDatosComunes(Vehiculo v) throws NegocioException {
        if (v.getMarca() == null || v.getMarca().isEmpty()) {
            throw new NegocioException("La marca es obligatoria.");
        }
        if (v.getModelo() == null || v.getModelo().isEmpty()) {
            throw new NegocioException("El modelo es obligatorio.");
        }
        int anioActual = Year.now().getValue();
        if (v.getAnioFabricacion() < 1980 || v.getAnioFabricacion() > anioActual) {
            throw new NegocioException("El año de fabricación debe estar entre 1980 y " + anioActual + ".");
        }
        if (v.getKilometraje() < 0) {
            throw new NegocioException("El kilometraje no puede ser negativo.");
        }
        if (v.getEstado() == null || v.getEstado().isEmpty()) {
            throw new NegocioException("Debe seleccionar un estado válido.");
        }
    }

    private void validarDatosEspecificos(Vehiculo v) throws NegocioException {
        if (v instanceof Auto a) {
            if (a.getCantidadPuertas() < 2 || a.getCantidadPuertas() > 5) {
                throw new NegocioException("La cantidad de puertas debe estar entre 2 y 5.");
            }
            if (a.getCombustible() == null || a.getCombustible().isEmpty()) {
                throw new NegocioException("Debe seleccionar el tipo de combustible.");
            }
        } else if (v instanceof Motocicleta m) {
            if (m.getCilindrada() < 50 || m.getCilindrada() > 2000) {
                throw new NegocioException("La cilindrada debe estar entre 50 y 2000 cc.");
            }
            if (m.getTipoUso() == null || m.getTipoUso().isEmpty()) {
                throw new NegocioException("Debe seleccionar el tipo de uso de la motocicleta.");
            }
        } else if (v instanceof Camion c) {
            if (c.getCapacidadCarga() < 0.1 || c.getCapacidadCarga() > 45.0) {
                throw new NegocioException("La capacidad de carga debe estar entre 0.1 y 45 toneladas.");
            }
            if (c.getCantidadEjes() < 2 || c.getCantidadEjes() > 9) {
                throw new NegocioException("La cantidad de ejes debe estar entre 2 y 9.");
            }
        }
    }

    private void validarPropietario(Propietario p) throws NegocioException {
        if (p.getRut() == null || p.getRut().isEmpty() || !p.getRut().contains("-") || p.getRut().length() < 9 || p.getRut().length() > 10) {
            throw new NegocioException("Formato de RUT inválido. Ejemplo: 12345678-9.");
        }
        if (p.getNombreCompleto() == null || p.getNombreCompleto().isEmpty()) {
            throw new NegocioException("El nombre del propietario es obligatorio.");
        }
        if (p.getTelefono() == null || p.getTelefono().length() != 9 || !soloNumeros(p.getTelefono())) {
            throw new NegocioException("El teléfono debe contener exactamente 9 dígitos.");
        }
    }
}