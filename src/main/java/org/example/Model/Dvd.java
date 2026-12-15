package org.example.Model;

public class Dvd extends Pelicula{
    private String region;
    private boolean incluyeExtras;

    public Dvd(int id, String titulo, int ano, double precioBase, int stock, String director, String genero, String region, boolean incluyeExtras) {
        super(id, titulo, ano, precioBase, stock, director, genero);
        setRegion(region);
        setIncluyeExtras(incluyeExtras);
    }
    @Override
    public double calcularPrecioFinal(){
        double precio = getPrecioBase();
        if(incluyeExtras){
            precio += 2000;
        }
        return Math.round(precio);
    }

    public boolean isIncluyeExtras() {
        return incluyeExtras;
    }

    public void setIncluyeExtras(boolean incluyeExtras) {
        this.incluyeExtras = incluyeExtras;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        if(region == null || region.isBlank()){
            throw new IllegalArgumentException("La region del dvd no puede estar vacia.");
        }
        this.region = region.trim();
    }

    @Override
    public String toString() {
        return "[DVD] " + super.toString() + " - Region: " + region + (incluyeExtras ? " (Edicion con Extras)" : "");
    }
}

