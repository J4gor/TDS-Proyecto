package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.Gasto;

public class GastoRepositorySQLite implements GastoRepository {

    private final BaseDatosSQLite baseDatos;

    public GastoRepositorySQLite(BaseDatosSQLite baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public boolean guardar(Gasto gasto) {

        String sql = "INSERT INTO gasto (importe_centimos, fecha, categoria_id) VALUES (?, ?, ?)";

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, gasto.getImporteCentimos());
            sentencia.setString(2, gasto.getFecha().toString());
            sentencia.setInt(3, gasto.getCategoria().getId());

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean actualizar(Gasto gasto) {

        String sql = "UPDATE gasto SET importe_centimos = ?, fecha = ?, categoria_id = ? WHERE id = ?";

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setLong(1, gasto.getImporteCentimos());
            sentencia.setString(2, gasto.getFecha().toString());
            sentencia.setInt(3, gasto.getCategoria().getId());
            sentencia.setInt(4, gasto.getId());

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean eliminar(int id) {

        String sql = "DELETE FROM gasto WHERE id = ?";

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Gasto> buscarTodos() {

        String sql = """
                SELECT g.id, g.importe_centimos, g.fecha, g.categoria_id, c.nombre
                FROM gasto g
                JOIN categoria c ON g.categoria_id = c.id
                ORDER BY g.fecha DESC
                """;

        List<Gasto> gastos = new ArrayList<>();

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {

            while (rs.next()) {

                Categoria categoria = new Categoria(rs.getInt("categoria_id"), rs.getString("nombre"));

                Gasto gasto = new Gasto(rs.getInt("id"), rs.getLong("importe_centimos"), LocalDateTime.parse(rs.getString("fecha")), categoria);

                gastos.add(gasto);
            }

            return gastos;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}