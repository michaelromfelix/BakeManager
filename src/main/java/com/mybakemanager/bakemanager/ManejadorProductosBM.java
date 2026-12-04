package com.mybakemanager.bakemanager;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ManejadorProductosBM {

    private ArrayList<Producto> productos;

    private String url;
    private String user;
    private String password;

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public ManejadorProductosBM(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection abrirConexion() {
        try {
            DriverManager.setLoginTimeout(10);
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean probarConexion() {
        Connection conn = abrirConexion();
        if (conn != null) {
            cerrarConexion(conn);
            return true;
        }
        return false;
    }

    //READ - PreparedStatement = traer lista de productos
    public ArrayList<Producto> getProductosPS() throws SQLException {
        productos = new ArrayList<>();
        String query = "SELECT id, nombre, precio, categoria, existencias FROM productos";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                String categoria = rs.getString("categoria");
                int existencias = rs.getInt("existencias");

                productos.add(new Producto(id, nombre, precio, categoria, existencias));
            }
        }

        return productos;
    }

    // CREATE - PreparedStatement
    public int insertarPS(Producto producto) throws SQLException {
        validarDatos(producto);
        String query = "INSERT INTO productos (nombre, precio, categoria, existencias) VALUES (?, ?, ?, ?)";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setString(3, producto.getCategoria());
            ps.setInt(4, producto.getExistencias());

            return ps.executeUpdate();
        }
    }

    // UPDATE - PreparedStatement
    public int actualizarPS(Producto producto) throws SQLException {
        validarDatos(producto);
        String query = "UPDATE productos SET nombre = ?, precio = ?, categoria = ?, existencias = ? WHERE id = ?";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setString(3, producto.getCategoria());
            ps.setInt(4, producto.getExistencias());
            ps.setInt(5, producto.getId());

            return ps.executeUpdate();
        }
    }

    // DELETE - PreparedStatement
    public int eliminarPS(int id) throws SQLException {
        String query = "DELETE FROM productos WHERE id = ?";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    // BUSCAR POR FILTROS - CallableStatement
    public ArrayList<Producto> getProductosPorFiltroCS(
            String nombreFiltro,
            String categoriaFiltro,
            double precioFiltro,
            int existenciasFiltro
    ) throws SQLException {
        ArrayList<Producto> lista = new ArrayList<>();
        String call = "{CALL obtener_productos_filtro(?, ?, ?, ?)}";

        try (Connection conn = abrirConexion();
             CallableStatement cs = conn.prepareCall(call)) {

            cs.setString(1, nombreFiltro);
            cs.setString(2, categoriaFiltro);
            cs.setDouble(3, precioFiltro);
            cs.setInt(4, existenciasFiltro);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    double precio = rs.getDouble("precio");
                    String categoria = rs.getString("categoria");
                    int existencias = rs.getInt("existencias");

                    lista.add(new Producto(id, nombre, precio, categoria, existencias));
                }
            }
        }

        return lista;
    }

    private void validarDatos(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (producto.getCategoria() == null || producto.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
        if (producto.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
        if (producto.getExistencias() < 0) {
            throw new IllegalArgumentException("Las existencias no pueden ser negativas");
        }
    }
}