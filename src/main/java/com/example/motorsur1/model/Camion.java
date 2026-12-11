package com.example.motorsur1.model;

public class Camion extends Vehiculo {
    private double capacidadCarga;
    private int cantidadEjes;

    public Camion(String patente, String marca, String modelo, int anioFabricacion, int kilometraje,
                  String estado, Propietario propietario, double capacidadCarga, int cantidadEjes) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, estado, propietario);
        this.capacidadCarga = capacidadCarga;
        this.cantidadEjes = cantidadEjes;
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        this.capacidadCarga = capacidadCarga;
    }

    public int getCantidadEjes() {
        return cantidadEjes;
    }

    public void setCantidadEjes(int cantidadEjes) {
        this.cantidadEjes = cantidadEjes;
    }

    @Override
    public String getTipo() {
        return "Camión";
    }

    @Override
    public double calcularCostoMantencion() {
        return 80000.0 + (15000.0 * cantidadEjes);
    }
}
