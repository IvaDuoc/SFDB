package dao;
import model.Pedido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {
    public void create(Pedido p) throws SQLException {
        String sql = "INSERT INTO pedido(direccion, tipo, estado) VALUES(?, ?, ?)";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getDireccion());
            ps.setString(2, p.getTipo());
            ps.setString(3, p.getEstado());
            ps.executeUpdate();
        }
    }

    public List<Pedido> readAll() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT id, direccion, tipo, estado FROM pedido";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pedido p = new Pedido();
                p.setId(rs.getInt("id"));
                p.setDireccion(rs.getString("direccion"));
                p.setTipo(rs.getString("tipo"));
                p.setEstado(rs.getString("estado"));
                lista.add(p);
            }
        }
        return lista;
    }

    public void update(Pedido p) throws SQLException {
        String sql = "UPDATE pedido SET direccion=?, tipo=?, estado=? WHERE id=?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getDireccion());
            ps.setString(2, p.getTipo());
            ps.setString(3, p.getEstado());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM pedido WHERE id=?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Ejemplo de lectura con filtro por estado o tipo (opcional)
    public List<Pedido> readByFiltro(String estado, String tipo) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT id, direccion, tipo, estado FROM pedido WHERE 1=1");
        if (estado != null && !estado.isBlank()) {
            sb.append(" AND estado = ?");
        }
        if (tipo != null && !tipo.isBlank()) {
            sb.append(" AND tipo = ?");
        }
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sb.toString())) {
            int index = 1;
            if (estado != null && !estado.isBlank()) {
                ps.setString(index++, estado);
            }
            if (tipo != null && !tipo.isBlank()) {
                ps.setString(index, tipo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido p = new Pedido();
                    p.setId(rs.getInt("id"));
                    p.setDireccion(rs.getString("direccion"));
                    p.setTipo(rs.getString("tipo"));
                    p.setEstado(rs.getString("estado"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }
}
