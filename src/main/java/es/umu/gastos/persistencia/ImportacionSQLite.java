package es.umu.gastos.persistencia;

import java.sql.*;
import java.util.*;

import es.umu.gastos.importacion.Movimiento;
import es.umu.gastos.modelo.*;

public class ImportacionSQLite implements ImportacionRepository {

    private final BaseDatosSQLite baseDatos;

    public ImportacionSQLite(BaseDatosSQLite baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public void guardar(List<Movimiento> movimientos) {

        try (Connection con = baseDatos.conectar()) {

            con.setAutoCommit(false);

            try {
                Map<String, CuentaCompartida> cuentas = prepararCuentas(con, movimientos);

                for (Movimiento m : movimientos) {
                    guardarMovimiento(con, m, cuentas.get(m.cuenta()));
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo importar el fichero", e);
        }
    }

    private Map<String, CuentaCompartida> prepararCuentas(Connection con, List<Movimiento> movimientos) throws SQLException {

        Map<String, List<String>> grupos = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (Movimiento m : movimientos) {

            if (m.cuenta().equalsIgnoreCase("Personal")) {
                continue;
            }

            grupos.putIfAbsent(m.cuenta(), new ArrayList<>());

            List<String> nombres = grupos.get(m.cuenta());

            boolean existe = nombres.stream()
                    .anyMatch(n -> n.equalsIgnoreCase(m.pagador()));

            if (!existe) {
                nombres.add(m.pagador());
            }
        }

        Map<String, CuentaCompartida> cuentas = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (CuentaCompartida cuenta : CuentaRepositorySQLite.leer(con)) {
            cuentas.put(cuenta.getNombre(), cuenta);
        }

        for (String nombre : grupos.keySet()) {

            if (!cuentas.containsKey(nombre)) {

                if (grupos.get(nombre).size() < 2) {
                    throw new IllegalArgumentException("Crea primero la cuenta " + nombre + " con sus participantes");
                }

                CuentaCompartida cuenta = new CuentaCompartida(nombre, grupos.get(nombre));

                CuentaRepositorySQLite.insertar(con, cuenta);
            }
        }

        for (CuentaCompartida cuenta : CuentaRepositorySQLite.leer(con)) {
            cuentas.put(cuenta.getNombre(), cuenta);
        }

        return cuentas;
    }

    private Categoria obtenerCategoria(Connection con, String nombre) throws SQLException {

        String sql = "SELECT id, nombre FROM categoria WHERE clave = ?";

        try (PreparedStatement sentencia = con.prepareStatement(sql)) {

            sentencia.setString(1, nombre.toLowerCase());

            try (ResultSet rs = sentencia.executeQuery()) {

                if (rs.next()) {
                    return new Categoria(rs.getInt("id"), rs.getString("nombre"));
                }
            }
        }

        String alta = "INSERT INTO categoria (clave, nombre) VALUES (?, ?)";

        try (PreparedStatement sentencia = con.prepareStatement(alta, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, nombre.toLowerCase());
            sentencia.setString(2, nombre);

            sentencia.executeUpdate();

            try (ResultSet rs = sentencia.getGeneratedKeys()) {

                if (!rs.next()) {
                    throw new SQLException("Falta el identificador de categoría");
                }

                return new Categoria(rs.getInt(1), nombre);
            }
        }
    }

    private void guardarMovimiento(Connection con, Movimiento m, CuentaCompartida cuenta) throws SQLException {

        Categoria categoria = obtenerCategoria(con, m.categoria());

        Gasto gasto;

        if (m.cuenta().equalsIgnoreCase("Personal")) {

            gasto = new Gasto(m.centimos(), m.fecha(), categoria);

        } else {

            Participante pagador = cuenta.getParticipantes().stream()
                    .filter(p -> p.getNombre().equalsIgnoreCase(m.pagador()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(m.pagador() + " no pertenece a " + cuenta));

            gasto = new GastoCompartido(m.centimos(), m.fecha(), categoria, pagador);
        }

        int id = GastoRepositorySQLite.insertar(con, gasto);

        String sql = "INSERT INTO detalle_importado (gasto_id, nota, medio, pagador_original) VALUES (?, ?, ?, ?)";

        try (PreparedStatement sentencia = con.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            sentencia.setString(2, m.nota());
            sentencia.setString(3, m.medio());
            sentencia.setString(4, m.pagador());

            sentencia.executeUpdate();
        }
    }
}