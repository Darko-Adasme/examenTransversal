package com.example.motorsur1.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // Constantes de conexión
    private static final String URL = "jdbc:mysql://localhost:3306/motorsur_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private ConexionBD() {
    }

    // Método para obtener la conexión
    public static Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
    }

    // Método para cerrar la conexión
    public static void cerrarConexion(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible cerrar la conexión a la base de datos.", e);
        }
    }
}
