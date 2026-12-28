package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.controlador.estrategia.EstrategiaAlerta;
import es.umu.gastos.controlador.estrategia.EstrategiaMensual;
import es.umu.gastos.controlador.estrategia.EstrategiaSemanal;
import es.umu.gastos.modelo.Alerta;
import es.umu.gastos.modelo.Categoria;

/**
 * Implementación SQLite del repositorio de alertas.
 */
public class AlertaRepositorySQLite implements AlertaRepository {

    private final BaseDatosSQLite baseDatos;

    public AlertaRepositorySQLite(BaseDatosSQLite baseDatos) {
        if (baseDatos == null) {
            throw new IllegalArgumentException("La base de datos no puede ser null");
        }
        this.baseDatos = baseDatos;
    }

    @Override
    public Alerta guardar(Alerta alerta) {
        if (alerta == null) {
            throw new IllegalArgumentException("La alerta no puede ser null");
        }

        String sqlInsertar = """
                INSERT INTO alerta (limite_centimos, estrategia, categoria_id)
                VALUES (?, ?, ?)
                """;

        String sqlActualizar = """
                UPDATE alerta
                SET limite_centimos = ?, estrategia = ?, categoria_id = ?
                WHERE id = ?
                """;

        try (Connection conexion = baseDatos.conectar()) {
            if (alerta.getId() > 0) {
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlActualizar)) {
                    rellenarParametros(sentencia, alerta);
                    sentencia.setInt(4, alerta.getId());
                    sentencia.executeUpdate();
                    return alerta;
                }
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(
                    sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
                rellenarParametros(sentencia, alerta);
                sentencia.executeUpdate();

                int idGenerado;
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (claves.next()) {
                        idGenerado = claves.getInt(1);
                    } else {
                        try (Statement consulta = conexion.createStatement();
                             ResultSet resultado = consulta.executeQuery(
                                     "SELECT last_insert_rowid()")) {
                            if (!resultado.next()) {
                                throw new SQLException("No se pudo obtener el ID de la alerta");
                            }
                            idGenerado = resultado.getInt(1);
                        }
                    }
                }

                return new Alerta(
                        idGenerado,
                        alerta.getLimiteCentimos(),
                        alerta.getCategoria(),
                        alerta.getEstrategia());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar la alerta", e);
        }
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM alerta WHERE id = ?";

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar la alerta", e);
        }
    }

    @Override
    public List<Alerta> buscarTodas() {
        String sql = """
                SELECT a.id, a.limite_centimos, a.estrategia,
                       c.id AS categoria_id, c.nombre AS categoria_nombre
                FROM alerta a
                LEFT JOIN categoria c ON a.categoria_id = c.id
                ORDER BY a.id
                """;

        List<Alerta> alertas = new ArrayList<>();

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                int categoriaId = resultado.getInt("categoria_id");
                Categoria categoria = resultado.wasNull()
                        ? null
                        : new Categoria(categoriaId, resultado.getString("categoria_nombre"));

                EstrategiaAlerta estrategia =
                        crearEstrategia(resultado.getString("estrategia"));

                alertas.add(new Alerta(
                        resultado.getInt("id"),
                        resultado.getLong("limite_centimos"),
                        categoria,
                        estrategia));
            }

            return alertas;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar las alertas", e);
        }
    }

    private void rellenarParametros(PreparedStatement sentencia, Alerta alerta)
            throws SQLException {
        sentencia.setLong(1, alerta.getLimiteCentimos());
        sentencia.setString(2, alerta.getTipoEstrategia());

        if (alerta.getCategoria() == null) {
            sentencia.setNull(3, java.sql.Types.INTEGER);
        } else {
            sentencia.setInt(3, alerta.getCategoria().getId());
        }
    }

    private EstrategiaAlerta crearEstrategia(String tipo) {
        return switch (tipo) {
            case "SEMANAL" -> new EstrategiaSemanal();
            case "MENSUAL" -> new EstrategiaMensual();
            default -> throw new IllegalArgumentException(
                    "Tipo de estrategia de alerta desconocido: " + tipo);
        };
    }
}
