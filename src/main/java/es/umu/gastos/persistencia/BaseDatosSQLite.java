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

    private static final String CREAR_TABLA_CUENTA = """
            CREATE TABLE IF NOT EXISTS cuenta (
                id INTEGER PRIMARY KEY,
                nombre TEXT NOT NULL UNIQUE
            )
            """;

    private static final String CREAR_TABLA_PARTICIPANTE = """
            CREATE TABLE IF NOT EXISTS participante (
                id INTEGER PRIMARY KEY,
                cuenta_id INTEGER NOT NULL,
                nombre TEXT NOT NULL,
                porcentaje INTEGER,
                FOREIGN KEY (cuenta_id) REFERENCES cuenta(id),
                UNIQUE(cuenta_id, nombre)
            )
            """;
    
    private static final String CREAR_TABLA_PAGO = """
            CREATE TABLE IF NOT EXISTS pago (
                gasto_id INTEGER PRIMARY KEY,
                participante_id INTEGER NOT NULL,
                FOREIGN KEY (gasto_id) REFERENCES gasto(id) ON DELETE CASCADE,
                FOREIGN KEY (participante_id) REFERENCES participante(id)
            )
            """;
    
    private static final String CREAR_TABLA_DETALLE_IMPORTADO = """
            CREATE TABLE IF NOT EXISTS detalle_importado (
                gasto_id INTEGER PRIMARY KEY,
                nota TEXT,
                medio TEXT,
                pagador_original TEXT,
                FOREIGN KEY (gasto_id) REFERENCES gasto(id) ON DELETE CASCADE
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
            sentencia.execute(CREAR_TABLA_CUENTA);
            sentencia.execute(CREAR_TABLA_PARTICIPANTE);
            sentencia.execute(CREAR_TABLA_PAGO);
            sentencia.execute(CREAR_TABLA_DETALLE_IMPORTADO);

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