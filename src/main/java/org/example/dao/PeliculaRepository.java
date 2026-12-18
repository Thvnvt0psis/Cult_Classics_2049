package org.example.dao;

import org.example.Model.Genero;
import org.example.Model.Pelicula;

import java.sql.SQLException;
import java.util.List;

public class PeliculaRepository {

    private final PeliculaDAO dao;

    public List<Pelicula> listarTodas() throws SQLException {
        return dao.listarTodas();
    }

    public PeliculaRepository(PeliculaDAO dao) {
        this.dao = dao;
    }

    public List<Pelicula> buscarPorTitulo (String filtro) throws SQLException {
        return dao.buscarPorTitulo(filtro);
    }

    public void guardar(Pelicula pelicula) throws SQLException {
        dao.insertar(pelicula);
    }

    public void actualizar(Pelicula pelicula) throws SQLException {
        dao.actualizar(pelicula);
    }

    public void eliminar(int id) throws SQLException {
        dao.eliminar(id);
    }

    public List<Genero> listarGeneros() throws SQLException {
        return dao.listarGeneros();
    }
}
