package org.example.dao;

import org.example.Model.Dvd;
import org.example.Model.Genero;
import org.example.Model.Pelicula;
import org.example.Model.Vhs;
import org.example.db.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDAOJDBC implements PeliculaDAO{

    private static final String SELECT_BASE =
            "SELECT p.id_pelicula, p.titulo, p.ano, p.precio_base, p.stock, p.director, " +
                    "p.id_genero, g.nombre AS nombre_genero, p.tipo_formato, " +
                    "p.region, p.incluye_extras, p.estado_cinta, p.es_coleccionista " +
                    "FROM pelicula p " +
                    "INNER JOIN genero g ON p.id_genero = g.id_genero ";

    @Override
    public List<Pelicula> listarTodas() throws SQLException {
        List<Pelicula> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY p.id_pelicula";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearPelicula(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Pelicula> buscarPorTitulo (String filtro) throws SQLException {
        List<Pelicula> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE p.titulo LIKE ? ORDER BY p.id_pelicula";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + filtro.trim() + "%");
            try (ResultSet rs =ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPelicula(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public void insertar(Pelicula p) throws SQLException {
        String sql = "INSERT INTO pelicula " +
                "(titulo, ano, precio_base, stock, director, id_genero, tipo_formato, " +
                "region, incluye_extras, estado_cinta, es_coleccionista) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            cargarParametrosComunes(ps, p);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo insertar la película: " + p.getTitulo());
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Pelicula p) throws SQLException {
        String sql = "UPDATE pelicula SET " +
                "titulo=?, ano=?, precio_base=?, stock=?, director=?, id_genero=?, " +
                "tipo_formato=?, region=?, incluye_extras=?, estado_cinta=?, es_coleccionista=? " +
                "WHERE id_pelicula=?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametrosComunes(ps, p);
            ps.setInt(12, p.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe una película con código " + p.getId());
            }
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM pelicula WHERE id_pelicula = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe una película con código " + id);
            }
        }
    }

    @Override
    public List<Genero> listarGeneros() throws SQLException {
        List<Genero> lista = new ArrayList<>();
        String sql = "SELECT id_genero, nombre FROM genero ORDER BY nombre";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Genero(rs.getInt("id_genero"), rs.getString("nombre")));
            }
        }
        return lista;
    }

    private void cargarParametrosComunes(PreparedStatement ps, Pelicula p) throws SQLException {
        ps.setString(1, p.getTitulo());
        ps.setInt(2, p.getAno());
        ps.setDouble(3, p.getPrecioBase());
        ps.setInt(4, p.getStock());
        ps.setString(5, p.getDirector());
        ps.setInt(6, p.getGenero().getId());

        if (p instanceof Dvd dvd) {
            ps.setString(7, "DVD");
            ps.setString(8, dvd.getRegion());
            ps.setBoolean(9, dvd.isIncluyeExtras());
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.BOOLEAN);
        } else if (p instanceof Vhs vhs) {
            ps.setString(7, "VHS");
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.BOOLEAN);
            ps.setString(10, vhs.getEstadoCinta());
            ps.setBoolean(11, vhs.isEsEdicionColeccionista());
        } else {
            throw new IllegalArgumentException("Tipo de película no soportado: " + p.getClass().getSimpleName());
        }
    }

    private Pelicula mapearPelicula(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pelicula");
        String titulo = rs.getString("titulo");
        int ano = rs.getInt("ano");
        double precioBase = rs.getDouble("precio_base");
        int stock = rs.getInt("stock");
        String director = rs.getString("director");
        Genero genero = new Genero(rs.getInt("id_genero"), rs.getString("nombre_genero"));
        String tipoFormato = rs.getString("tipo_formato");

        if ("VHS".equalsIgnoreCase(tipoFormato)) {
            String estadoCinta = rs.getString("estado_cinta");
            boolean esColeccionista = rs.getBoolean("es_coleccionista");
            return new Vhs(id, titulo, ano, precioBase, stock, director, genero, estadoCinta, esColeccionista);
        } else {
            String region = rs.getString("region");
            boolean incluyeExtras = rs.getBoolean("incluye_extras");
            return new Dvd(id, titulo, ano, precioBase, stock, director, genero, region, incluyeExtras);
        }
    }
}
