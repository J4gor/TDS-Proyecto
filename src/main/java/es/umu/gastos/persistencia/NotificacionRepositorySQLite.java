package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.modelo.Notificacion;

/**
 * Implementación SQLite del repositorio de notificaciones.
 */
public class NotificacionRepositorySQLite implements NotificacionRepository {

    private final BaseDatosSQLite baseDatos;

    public NotificacionRepositorySQLite(BaseDatosSQLite baseDatos) {
        if (baseDatos == null) {
            throw new IllegalArgumentException("La base de datos no puede ser null");
        }
        this.baseDatos = baseDatos;
    }

    @Override
    public boolean guardar(Notificacion notificacion) {
        if (notificacion == null) {
            throw new IllegalArgumentException("La notificación no puede ser null");
        }

        String sql = """
                INSERT INTO notificacion (
                    alerta_id,
                    periodo_inicio,
                    importe_gasto_centimos,
                    fecha_generacion,
                    mensaje
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, notificacion.getAlertaId());
            sentencia.setString(2, notificacion.getPeriodoInicio().toString());
            sentencia.setLong(3, notificacion.getImporteGastoCentimos());
            sentencia.setString(4, notificacion.getFechaGeneracion().toString());
            sentencia.setString(5, notificacion.getMensaje());

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            // Una notificación duplicada para el mismo periodo viola la restricción UNIQUE.
            if (e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("unique")) {
                return false;
            }
            throw new RuntimeException("Error al guardar la notificación", e);
        }
    }

    @Override
    public boolean existeParaPeriodo(int alertaId, LocalDateTime periodoInicio) {
        String sql = """
                SELECT 1
                FROM notificacion
                WHERE alerta_id = ? AND periodo_inicio = ?
                LIMIT 1
                """;

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, alertaId);
            sentencia.setString(2, periodoInicio.toString());

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al comprobar si existe la notificación del periodo", e);
        }
    }

    @Override
    public List<Notificacion> buscarTodas() {
        String sql = """
                SELECT id, alerta_id, periodo_inicio, importe_gasto_centimos,
                       fecha_generacion, mensaje
                FROM notificacion
                ORDER BY fecha_generacion DESC, id DESC
                """;

        List<Notificacion> notificaciones = new ArrayList<>();

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                notificaciones.add(new Notificacion(
                        resultado.getInt("id"),
                        resultado.getInt("alerta_id"),
                        LocalDateTime.parse(resultado.getString("periodo_inicio")),
                        resultado.getLong("importe_gasto_centimos"),
                        LocalDateTime.parse(resultado.getString("fecha_generacion")),
                        resultado.getString("mensaje")));
            }

            return notificaciones;

        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar las notificaciones", e);
        }
    }
}
