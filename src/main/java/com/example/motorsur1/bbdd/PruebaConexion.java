package com.example.motorsur1.bbdd;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("Conexión a la base de datos MotorSur establecida correctamente!");
        } catch (PersistenciaException | SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
