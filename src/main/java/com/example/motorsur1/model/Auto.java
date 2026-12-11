package com.example.motorsur1.model;


public class Auto extends Vehiculo {
    private int cantidadPuertas;
    private String combustible; // BENCINA, DIESEL, ELECTRICO

    public Auto(String patente, String marca, String modelo, int anioFabricacion, int kilometraje,
                String estado, Propietario propietario, int cantidadPuertas, String combustible) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, estado, propietario);
        this.cantidadPuertas = cantidadPuertas;
        this.combustible = combustible;
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public void setCantidadPuertas(int cantidadPuertas) {
        this.cantidadPuertas = cantidadPuertas;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    @Override
    public String getTipo() {
        return "Auto";
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 45000.0;
        if ("DIESEL".equalsIgnoreCase(combustible) || "DIÉSEL".equalsIgnoreCase(combustible)) {
            costo += 12000.0;
        } else if ("ELECTRICO".equalsIgnoreCase(combustible) || "ELÉCTRICO".equalsIgnoreCase(combustible)) {
            costo -= 10000.0;
        }
        return costo;
    }
}

