package org.example.dao;

import org.example.Model.Genero;
import org.example.Model.Pelicula;

import java.sql.SQLException;
import java.util.List;

public interface PeliculaDAO {
    List<Pelicula> listarTodas() throws SQLException;
    List<Pelicula> buscarPorTitulo(String filtro) throws SQLException;
    void insertar (Pelicula pelicula) throws SQLException;
    void actualizar (Pelicula pelicula) throws SQLException;
    void eliminar (int id) throws SQLException;
    List<Genero> listarGeneros() throws SQLException;
}
