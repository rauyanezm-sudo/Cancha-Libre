package cl.duoc.canchalibre.dao;

import cl.duoc.canchalibre.bd.ConexionBD;
import cl.duoc.canchalibre.modelo.Balon;
import cl.duoc.canchalibre.modelo.BalonBasquet;
import cl.duoc.canchalibre.modelo.BalonFutbol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BalonDAO {

    public boolean insertar(Balon balon) throws SQLException {
        String sql = "INSERT INTO balon (tipo_balon, marca, anio_fabricacion, stock, precio_base, " +
                "peso_gramos, certificacion_oficial, incluye_inflador, tamano_aro, uso_exterior) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            rellenarStatement(ps, balon);
            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        balon.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public List<Balon> listarTodos() throws SQLException {
        String sql = "SELECT * FROM balon ORDER BY id ASC";
        List<Balon> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearBalon(rs));
            }
        }
        return lista;
    }

    public List<Balon> buscarPorTipo(String tipo) throws SQLException {
        String sql = "SELECT * FROM balon WHERE tipo_balon = ? ORDER BY id ASC";
        List<Balon> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearBalon(rs));
                }
            }
        }
        return lista;
    }

    public boolean actualizar(Balon balon) throws SQLException {
        String sql = "UPDATE balon SET tipo_balon = ?, marca = ?, anio_fabricacion = ?, stock = ?, " +
                "precio_base = ?, peso_gramos = ?, certificacion_oficial = ?, incluye_inflador = ?, " +
                "tamano_aro = ?, uso_exterior = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            rellenarStatement(ps, balon);
            ps.setInt(11, balon.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM balon WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void rellenarStatement(PreparedStatement ps, Balon balon) throws SQLException {
        ps.setString(1, balon.getTipoBalon());
        ps.setString(2, balon.getMarca());
        ps.setInt(3, balon.getAnioFabricacion());
        ps.setInt(4, balon.getStock());
        ps.setDouble(5, balon.getPrecioBase());

        if (balon instanceof BalonFutbol bf) {
            ps.setInt(6, bf.getPesoGramos());
            ps.setBoolean(7, bf.isCertificacionOficial());
            ps.setBoolean(8, bf.isIncluyeInflador());
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.BOOLEAN);
        } else if (balon instanceof BalonBasquet bb) {
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.BOOLEAN);
            ps.setInt(9, bb.getTamanoAro());
            ps.setBoolean(10, bb.isUsoExterior());
        } else {
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.BOOLEAN);
        }
    }

    private Balon mapearBalon(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo_balon");
        String marca = rs.getString("marca");
        int anio = rs.getInt("anio_fabricacion");
        int stock = rs.getInt("stock");
        double precioBase = rs.getDouble("precio_base");

        if ("FUTBOL".equalsIgnoreCase(tipo)) {
            int peso = rs.getInt("peso_gramos");
            boolean cert = rs.getBoolean("certificacion_oficial");
            boolean inflador = rs.getBoolean("incluye_inflador");
            return new BalonFutbol(id, marca, anio, stock, precioBase, peso, cert, inflador);
        } else {
            int aro = rs.getInt("tamano_aro");
            boolean exterior = rs.getBoolean("uso_exterior");
            return new BalonBasquet(id, marca, anio, stock, precioBase, aro, exterior);
        }
    }
}