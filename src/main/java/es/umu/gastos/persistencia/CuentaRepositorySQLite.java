package es.umu.gastos.persistencia;

import java.sql.*;
import java.util.*;

import es.umu.gastos.modelo.*;

public class CuentaRepositorySQLite implements CuentaRepository {

    private final BaseDatosSQLite base;

    public CuentaRepositorySQLite(BaseDatosSQLite base) {
        this.base = base;
    }

    @Override
    public void guardar(CuentaCompartida cuenta) {

        try (Connection con = base.conectar()) {

            con.setAutoCommit(false);

            try {
                insertar(con, cuenta);
                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar la cuenta", e);
        }
    }

    static void insertar(Connection con, CuentaCompartida cuenta) throws SQLException {

        String sqlCuenta = "INSERT INTO cuenta(nombre) VALUES (?)";

        String sqlParticipante = """
                INSERT INTO participante(cuenta_id, nombre, porcentaje)
                VALUES ((SELECT id FROM cuenta WHERE nombre = ?), ?, ?)
                """;

        try (PreparedStatement alta = con.prepareStatement(sqlCuenta);
             PreparedStatement persona = con.prepareStatement(sqlParticipante)) {

            alta.setString(1, cuenta.getNombre());
            alta.executeUpdate();

            int i = 0;

            for (Participante p : cuenta.getParticipantes()) {

                persona.setString(1, cuenta.getNombre());
                persona.setString(2, p.getNombre());

                if (cuenta.porcentajes().isEmpty()) {
                    persona.setNull(3, Types.INTEGER);
                } else {
                    persona.setInt(3, cuenta.porcentajes().get(i));
                }

                persona.executeUpdate();
                i++;
            }
        }
    }

    @Override
    public List<CuentaCompartida> buscarTodas() {

        try (Connection con = base.conectar()) {
            return leer(con);

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron leer las cuentas", e);
        }
    }

    static List<CuentaCompartida> leer(Connection con) throws SQLException {

        List<CuentaCompartida> cuentas = new ArrayList<>();

        String sqlCuenta = "SELECT * FROM cuenta ORDER BY nombre";

        String sqlParticipante = "SELECT * FROM participante WHERE cuenta_id = ? ORDER BY id";

        try (Statement consulta = con.createStatement();
             ResultSet rs = consulta.executeQuery(sqlCuenta);
             PreparedStatement personas = con.prepareStatement(sqlParticipante)) {

            while (rs.next()) {

                List<Participante> miembros = new ArrayList<>();
                List<Integer> pesos = new ArrayList<>();

                personas.setInt(1, rs.getInt("id"));

                try (ResultSet fila = personas.executeQuery()) {

                    while (fila.next()) {

                        Participante participante = new Participante(
                                fila.getInt("id"), fila.getString("nombre"));

                        miembros.add(participante);

                        int porcentaje = fila.getInt("porcentaje");

                        if (!fila.wasNull()) {
                            pesos.add(porcentaje);
                        }
                    }
                }

                Reparto reparto;

                if (pesos.isEmpty()) {
                    reparto = new RepartoEquitativo();
                } else {
                    reparto = new RepartoPorcentajes(pesos);
                }

                CuentaCompartida cuenta = new CuentaCompartida(
                        rs.getInt("id"), rs.getString("nombre"), miembros, reparto);

                cuentas.add(cuenta);
            }
        }

        return cuentas;
    }
}