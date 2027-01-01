package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.modelo.Categoria;
import es.umu.gastos.modelo.Gasto;
import es.umu.gastos.modelo.GastoCompartido;
import es.umu.gastos.modelo.Participante;

public class GastoRepositorySQLite implements GastoRepository {

    private final BaseDatosSQLite baseDatos;

    public GastoRepositorySQLite(BaseDatosSQLite baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public boolean guardar(Gasto gasto) {

        try (Connection con = baseDatos.conectar()) {

            con.setAutoCommit(false);

            try {
                insertar(con, gasto);
                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar el gasto", e);
        }
    }

    static int insertar(Connection con, Gasto gasto) throws SQLException {

        String sql = "INSERT INTO gasto (importe_centimos, fecha, categoria_id) VALUES (?, ?, ?)";

        int id;

        try (PreparedStatement sentencia = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setLong(1, gasto.getImporteCentimos());
            sentencia.setString(2, gasto.getFecha().toString());
            sentencia.setInt(3, gasto.getCategoria().getId());

            sentencia.executeUpdate();

            try (ResultSet rs = sentencia.getGeneratedKeys()) {

                if (!rs.next()) {
                    throw new SQLException("No se pudo obtener el identificador");
                }

                id = rs.getInt(1);
            }
        }

        if (gasto instanceof GastoCompartido compartido) {

            String sqlPago = "INSERT INTO pago (gasto_id, participante_id) VALUES (?, ?)";

            try (PreparedStatement sentencia = con.prepareStatement(sqlPago)) {

                sentencia.setInt(1, id);
                sentencia.setInt(2, compartido.getPagador().getId());

                sentencia.executeUpdate();
            }
        }

        return id;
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
                SELECT g.id, g.importe_centimos, g.fecha, g.categoria_id,
                       c.nombre, p.id AS pid, p.nombre AS pagador,
                       a.nombre AS cuenta
                FROM gasto g
                JOIN categoria c ON g.categoria_id = c.id
                LEFT JOIN pago x ON x.gasto_id = g.id
                LEFT JOIN participante p ON p.id = x.participante_id
                LEFT JOIN cuenta a ON a.id = p.cuenta_id
                ORDER BY g.fecha DESC, g.id DESC
                """;

        List<Gasto> gastos = new ArrayList<>();

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {

            while (rs.next()) {

                Categoria categoria = new Categoria(rs.getInt("categoria_id"), rs.getString("nombre"));

                int id = rs.getInt("id");
                long importe = rs.getLong("importe_centimos");
                LocalDateTime fecha = LocalDateTime.parse(rs.getString("fecha"));

                Gasto gasto;

                if (rs.getString("cuenta") != null) {

                    Participante pagador = new Participante(rs.getInt("pid"), rs.getString("pagador"));

                    gasto = new GastoCompartido(id, importe, fecha, categoria, pagador, rs.getString("cuenta"));

                } else {

                    gasto = new Gasto(id, importe, fecha, categoria);
                }

                gastos.add(gasto);
            }

            return gastos;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}