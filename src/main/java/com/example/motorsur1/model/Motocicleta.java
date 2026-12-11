package com.example.motorsur1.model;

public class Motocicleta extends Vehiculo {
    private int cilindrada;
    private String tipoUso; // URBANA, DEPORTIVA, TODOTERRENO

    public Motocicleta(String patente, String marca, String modelo, int anioFabricacion, int kilometraje,
                       String estado, Propietario propietario, int cilindrada, String tipoUso) {
        super(patente, marca, modelo, anioFabricacion, kilometraje, estado, propietario);
        this.cilindrada = cilindrada;
        this.tipoUso = tipoUso;
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        this.cilindrada = cilindrada;
    }

    public String getTipoUso() {
        return tipoUso;
    }

    public void setTipoUso(String tipoUso) {
        this.tipoUso = tipoUso;
    }

    @Override
    public String getTipo() {
        return "Motocicleta";
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 28000.0;
        if (cilindrada > 250) {
            costo += 7000.0;
        }
        return costo;
    }
}
