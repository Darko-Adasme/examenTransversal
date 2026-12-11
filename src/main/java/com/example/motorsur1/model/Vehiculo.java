package com.example.motorsur1.model;

public abstract class Vehiculo implements Mantenible {
    private final String patente;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private int kilometraje;
    private String estado; // "Recibido", "En reparación", "Listo", "Entregado"
    private Propietario propietario;
    private boolean descuentoAplicado;

    protected Vehiculo(String patente, String marca, String modelo, int anioFabricacion,
                       int kilometraje, String estado, Propietario propietario) {
        this.patente = patente != null ? patente.toUpperCase().trim() : null;
        this.marca = marca;
        this.modelo = modelo;
        this.anioFabricacion = anioFabricacion;
        this.kilometraje = kilometraje;
        this.estado = (estado != null && !estado.isBlank()) ? estado : "Recibido";
        this.propietario = propietario;
        this.descuentoAplicado = false;
    }

    public String getPatente() {
        return patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = anioFabricacion;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        this.kilometraje = kilometraje;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    public boolean isDescuentoAplicado() {
        return descuentoAplicado;
    }

    public void setDescuentoAplicado(boolean descuentoAplicado) {
        this.descuentoAplicado = descuentoAplicado;
    }

    public abstract String getTipo();

    public double getCostoFinal() {
        double base = calcularCostoMantencion();
        return descuentoAplicado ? base * 0.90 : base;
    }

    @Override
    public String generarDetalleOrdenTrabajo() {
        return String.format("[%s] %s %s (%d) - %,d km | Estado: %s | Costo: $%,.0f",
                patente, marca, modelo, anioFabricacion, kilometraje, estado, getCostoFinal());
    }
}
