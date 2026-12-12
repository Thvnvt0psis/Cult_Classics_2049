package org.example.Model;

import java.time.Year;

public abstract class Pelicula implements Vendible {
    private int id;
    private String titulo;
    private int ano;
    private double precioBase;
    private int stock;
    private String director;
    private String genero;

    public Pelicula(int id, String titulo, int ano, double precioBase, int stock, String director, String genero) {
        setId(id);
        setTitulo(titulo);
        setAno(ano);
        setPrecioBase(precioBase);
        setStock(stock);
        setDirector(director);
        setGenero(genero);
    }

    public abstract double calcularPrecioFinal();

    public double calcularPrecioFinal(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }
        double total = calcularPrecioFinal() * cantidad;
        if (cantidad >= 3) {
            total *= 0.90;
        }
        return Math.round(total);
    }

    @Override
    public double aplicarDescuento(double porcentaje){
        if(porcentaje < 0 || porcentaje > 50){
            throw new IllegalArgumentException("El descuento debe estar entre 0% y 50%.");
        }
        return Math.round(calcularPrecioFinal() * (1 - porcentaje / 100.0 ));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id <= 0){
            throw new IllegalArgumentException("El ID debe ser mayor a 0.");
        }
        this.id =id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if(titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("El titulo no puede estar vacio.");
        }
        this.titulo = titulo.trim();
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        int anoActual = Year.now().getValue();
        if(ano < 1888 || ano > anoActual){
            throw new IllegalArgumentException("El año debe estar entre 1888 y " + anoActual + ".");
        }
        this.ano = ano;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if(precioBase <= 0){
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if(stock < 0){
            throw new IllegalArgumentException("El stock debe ser mayor a 0.");
        }
        this.stock = stock;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        if(director == null || director.isBlank()){
            throw new IllegalArgumentException("El director no puede estar vacio.");
        }
        this.director = director.trim();
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if(genero == null || genero.isBlank()){
            throw new IllegalArgumentException("El genero no puede estar vacio.");
        }
        this.genero = genero.trim();
    }
    @Override
    public String toString(){        return titulo + "(" + ano + ")";
    }

}
