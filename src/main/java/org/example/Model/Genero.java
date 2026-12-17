package org.example.Model;

public class Genero {
    private int id;
    private String nombre;

    public Genero(int id, String nombre){
        setId(id);
        setNombre(nombre);
    }

    public Genero(String nombre){
        setNombre(nombre);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID del genero no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del genero no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }
    @Override
    public String toString(){
        return nombre;
    }
}
