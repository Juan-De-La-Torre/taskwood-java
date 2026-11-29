package com.taskwood.inventario.dao;

import com.taskwood.inventario.modelo.Producto;
import com.taskwood.inventario.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO: unico lugar con SQL. Todas las consultas son preparadas (evitan inyeccion SQL). */
public class ProductoDAO {

    public List<Producto> listar(String buscar) throws SQLException {
        String sql = "SELECT id, nombre, categoria, stock, minimo FROM productos "
                   + "WHERE nombre LIKE ? ORDER BY nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + (buscar == null ? "" : buscar.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Producto obtener(int id) throws SQLException {
        String sql = "SELECT id, nombre, categoria, stock, minimo FROM productos WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (nombre, categoria, stock, minimo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getMinimo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public boolean actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET nombre = ?, categoria = ?, stock = ?, minimo = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria());
            ps.setInt(3, p.getStock());
            ps.setInt(4, p.getMinimo());
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM productos WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getString("categoria"),
                rs.getInt("stock"), rs.getInt("minimo"));
    }
}
