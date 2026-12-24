package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class BaseDatosSQLite {

    private static final String CREAR_TABLA_CATEGORIA = """
            CREATE TABLE IF NOT EXISTS categoria (
                id INTEGER PRIMARY KEY,
                clave TEXT NOT NULL UNIQUE,
                nombre TEXT NOT NULL
            )
            """;
    
    private static final String CREAR_TABLA_GASTO = """
            CREATE TABLE IF NOT EXISTS gasto (
                id INTEGER PRIMARY KEY,
                importe_centimos INTEGER NOT NULL CHECK (importe_centimos > 0),
                fecha TEXT NOT NULL,
                categoria_id INTEGER NOT NULL,
                FOREIGN KEY (categoria_id) REFERENCES categoria(id)
            )
            """;

    private final String url;

    public BaseDatosSQLite(String fichero) {
        this.url = "jdbc:sqlite:" + fichero;
        crearTablas();
    }

    private void crearTablas() {
        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement()) {

            sentencia.execute(CREAR_TABLA_CATEGORIA);
            sentencia.execute(CREAR_TABLA_GASTO);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Connection conectar() throws SQLException {
        Properties propiedades = new Properties();
        propiedades.setProperty("foreign_keys", "true");

        return DriverManager.getConnection(url, propiedades);
    }
}