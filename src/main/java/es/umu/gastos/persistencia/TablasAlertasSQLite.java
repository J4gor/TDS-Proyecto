package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Crea las tablas SQLite necesarias para almacenar alertas y notificaciones.
 *
 * Esta clase utiliza la conexión de BaseDatosSQLite y no modifica esa clase
 * compartida del proyecto.
 */
public class TablasAlertasSQLite {

    private final BaseDatosSQLite baseDatos;

    public TablasAlertasSQLite(BaseDatosSQLite baseDatos) {
        if (baseDatos == null) {
            throw new IllegalArgumentException("La base de datos no puede ser null");
        }

        this.baseDatos = baseDatos;
        crearTablas();
    }

    private void crearTablas() {
        String crearTablaAlerta = """
                CREATE TABLE IF NOT EXISTS alerta (
                    id INTEGER PRIMARY KEY,
                    limite_centimos INTEGER NOT NULL CHECK (limite_centimos > 0),
                    estrategia TEXT NOT NULL
                        CHECK (estrategia IN ('SEMANAL', 'MENSUAL')),
                    categoria_id INTEGER,
                    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
                )
                """;

        String crearTablaNotificacion = """
                CREATE TABLE IF NOT EXISTS notificacion (
                    id INTEGER PRIMARY KEY,
                    alerta_id INTEGER NOT NULL,
                    periodo_inicio TEXT NOT NULL,
                    importe_gasto_centimos INTEGER NOT NULL
                        CHECK (importe_gasto_centimos >= 0),
                    fecha_generacion TEXT NOT NULL,
                    mensaje TEXT NOT NULL,
                    UNIQUE (alerta_id, periodo_inicio)
                )
                """;

        try (Connection conexion = baseDatos.conectar();
             Statement sentencia = conexion.createStatement()) {

            sentencia.execute(crearTablaAlerta);
            sentencia.execute(crearTablaNotificacion);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al crear las tablas de alertas y notificaciones", e);
        }
    }
}
