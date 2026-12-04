package com.mybakemanager.bakemanager;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ManejadorMovimientosBM {

    private final String url;
    private final String usuario;
    private final String password;

    public ManejadorMovimientosBM(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    private Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    public boolean registrarVenta(int productoId, int cantidad, String clienteNota) throws SQLException {
        if (productoId <= 0) {
            throw new IllegalArgumentException("Debes seleccionar un producto válido.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a vender debe ser un número entero mayor a 0.");
        }

        String notaLimpia = (clienteNota == null || clienteNota.isBlank())
                ? "Mostrador"
                : clienteNota.trim();

        String sql = "{CALL registrar_venta(?, ?, ?)}";

        try (Connection conn = obtenerConexion();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, productoId);
            cs.setInt(2, cantidad);
            cs.setString(3, notaLimpia);
            cs.execute();
            return true;
        }
    }

    public boolean registrarEntrada(int productoId, int cantidad, String origen) throws SQLException {
        if (productoId <= 0) {
            throw new IllegalArgumentException("Debes seleccionar un producto válido.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de entrada debe ser un número entero mayor a 0.");
        }

        String origenLimpio = (origen == null || origen.isBlank())
                ? "Horno / Proveedor"
                : origen.trim();

        String sql = "{CALL registrar_entrada(?, ?, ?)}";

        try (Connection conn = obtenerConexion();
             CallableStatement cs = conn.prepareCall(sql)) {

            cs.setInt(1, productoId);
            cs.setInt(2, cantidad);
            cs.setString(3, origenLimpio);
            cs.execute();
            return true;
        }
    }

    public List<Producto> listarProductos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, precio, categoria, existencias FROM productos ORDER BY nombre ASC";

        try (Connection conn = obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("categoria"),
                        rs.getInt("existencias")
                );
                lista.add(p);
            }
        }
        return lista;
    }
}