package dao;
import model.Entrega;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class EntregaDAO {

    public void create(Entrega e) throws SQLException {
        String sql = "INSERT INTO entrega(id_pedido, id_repartidor, fecha, hora) VALUES(?, ?, ?, ?)";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, e.getIdPedido());
            ps.setInt(2, e.getIdRepartidor());
            ps.setDate(3, Date.valueOf(e.getFecha()));
            ps.setTime(4, Time.valueOf(e.getHora()));
            ps.executeUpdate();
        }
    }

    public List<Entrega> readAll() throws SQLException {
        List<Entrega> lista = new ArrayList<>();
        String sql = "SELECT id, id_pedido, id_repartidor, fecha, hora FROM entrega";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Entrega e = new Entrega();
                e.setId(rs.getInt("id"));
                e.setIdPedido(rs.getInt("id_pedido"));
                e.setIdRepartidor(rs.getInt("id_repartidor"));
                e.setFecha(rs.getDate("fecha").toLocalDate());
                e.setHora(rs.getTime("hora").toLocalTime());
                lista.add(e);
            }
        }
        return lista;
    }

    public void update(Entrega e) throws SQLException {
        String sql = "UPDATE entrega SET id_pedido=?, id_repartidor=?, fecha=?, hora=? WHERE id=?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, e.getIdPedido());
            ps.setInt(2, e.getIdRepartidor());
            ps.setDate(3, Date.valueOf(e.getFecha()));
            ps.setTime(4, Time.valueOf(e.getHora()));
            ps.setInt(5, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM entrega WHERE id=?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Listar por pedido o repartidor (opcional)
    public List<Entrega> readByPedido(int idPedido) throws SQLException {
        List<Entrega> lista = new ArrayList<>();
        String sql = "SELECT id, id_pedido, id_repartidor, fecha, hora FROM entrega WHERE id_pedido=?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Entrega e = new Entrega();
                    e.setId(rs.getInt("id"));
                    e.setIdPedido(rs.getInt("id_pedido"));
                    e.setIdRepartidor(rs.getInt("id_repartidor"));
                    e.setFecha(rs.getDate("fecha").toLocalDate());
                    e.setHora(rs.getTime("hora").toLocalTime());
                    lista.add(e);
                }
            }
        }
        return lista;
    }

    public List<Entrega> readByRepartidor(int idRepartidor) throws SQLException {
        List<Entrega> lista = new ArrayList<>();
        String sql = "SELECT id, id_pedido, id_repartidor, fecha, hora FROM entrega WHERE id_repartidor=?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idRepartidor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Entrega e = new Entrega();
                    e.setId(rs.getInt("id"));
                    e.setIdPedido(rs.getInt("idpedido"));
                    e.setIdRepartidor(rs.getInt("id_repartidor"));
                    e.setFecha(rs.getDate("fecha").toLocalDate());
                    e.setHora(rs.getTime("hora").toLocalTime());
                    lista.add(e);
                }
            }
        }
        return lista;
    }
}
