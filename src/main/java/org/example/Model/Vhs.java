package org.example.Model;

public class Vhs extends Pelicula{
    private String estadoCinta;
    private boolean esEdicionColeccionista;

    public Vhs(int id, String titulo, int ano, double precioBase, int stock, String director, Genero genero, String estadoCinta, boolean esEdicionColeccionista) {
        super(id, titulo, ano, precioBase, stock, director, genero);
        setEstadoCinta(estadoCinta);
        setEsEdicionColeccionista(esEdicionColeccionista);
    }
    @Override
    public double calcularPrecioFinal(){
        double precio = getPrecioBase();
        if(esEdicionColeccionista){
            precio *= 1.25;
        }
        if(estadoCinta.equalsIgnoreCase("Desgastada")){
            precio *=0.85;
        }
        return Math.round(precio);
    }

    public String getEstadoCinta() {
        return estadoCinta;
    }

    public void setEstadoCinta(String estadoCinta) {
        if (estadoCinta == null || estadoCinta.isBlank()) {
            throw new IllegalArgumentException("El estado de la cinta no puede estar vacio.");
        }
        this.estadoCinta = estadoCinta.trim();
    }

    public boolean isEsEdicionColeccionista() {
        return esEdicionColeccionista;
    }

    public void setEsEdicionColeccionista(boolean esEdicionColeccionista) {
        this.esEdicionColeccionista = esEdicionColeccionista;
    }

    @Override
    public String toString() {
        return "[VHS] " + super.toString() + " - Estado: " + estadoCinta + (esEdicionColeccionista ? " (Coleccionista)" : "");
    }
}

