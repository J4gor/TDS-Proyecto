package es.umu.gastos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import es.umu.gastos.modelo.Categoria;

public class CategoriaRepositorySQLite implements CategoriaRepository {

    private final BaseDatosSQLite baseDatos;

    public CategoriaRepositorySQLite(BaseDatosSQLite baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public boolean guardar(Categoria categoria) {

        String sql = "INSERT INTO categoria (clave, nombre) VALUES (?, ?)";

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, categoria.getNombre().toLowerCase());
            sentencia.setString(2, categoria.getNombre());

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Categoria> buscarTodas() {

    	String sql = "SELECT id, nombre FROM categoria ORDER BY clave";

        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexion = baseDatos.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet rs = sentencia.executeQuery()) {

            while (rs.next()) {
            	Categoria categoria = new Categoria(rs.getInt("id"), rs.getString("nombre"));
            	
                categorias.add(categoria);
            }

            return categorias;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}