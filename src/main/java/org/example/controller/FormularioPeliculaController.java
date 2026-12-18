package org.example.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.Model.Dvd;
import org.example.Model.Genero;
import org.example.Model.Pelicula;
import org.example.Model.Vhs;
import org.example.dao.PeliculaRepository;

import java.sql.SQLException;
import java.util.List;

public class FormularioPeliculaController {

    private static final String DVD = "DVD";
    private static final String VHS = "VHS";

    @FXML private Text txtEncabezado;
    @FXML private Label lblCodigo;
    @FXML private Label lblFormato;
    @FXML private ComboBox<String> cmbFormatoNuevo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtDirector;
    @FXML private ComboBox<Genero> cmbGenero;
    @FXML private TextField txtAno;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtStock;

    @FXML private GridPane panelDvd;
    @FXML private TextField txtRegion;
    @FXML private CheckBox chkIncluyeExtras;

    @FXML private GridPane panelVhs;
    @FXML private ComboBox<String> cmbEstadoCinta;
    @FXML private CheckBox chkColeccionista;

    private PeliculaRepository repository;
    // null = modo Agregar; distinto de null = modo Modificar
    private Pelicula pelicula;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbEstadoCinta.setItems(FXCollections.observableArrayList("Impecable", "Buena", "Desgastada"));
        cmbFormatoNuevo.setItems(FXCollections.observableArrayList(DVD, VHS));
    }

    /** Prepara el formulario en modo Agregar (película nueva). */
    public void nuevaPelicula(List<Genero> generos, PeliculaRepository repository) {
        this.pelicula = null;
        this.repository = repository;

        txtEncabezado.setText("Agregar Película");
        lblCodigo.setText("(se asigna automáticamente)");
        cmbGenero.setItems(FXCollections.observableArrayList(generos));

        // En modo Agregar el usuario elige el formato; el Label se oculta.
        mostrar(lblFormato, false);
        mostrar(cmbFormatoNuevo, true);
        cmbFormatoNuevo.setValue(DVD);
        mostrarPanelFormato(true);
    }

    /** Prepara el formulario en modo Modificar con los datos de la película seleccionada. */
    public void setPelicula(Pelicula pelicula, List<Genero> generos, PeliculaRepository repository) {
        this.pelicula = pelicula;
        this.repository = repository;

        txtEncabezado.setText("Modificar Película");
        lblCodigo.setText(String.valueOf(pelicula.getId()));
        txtTitulo.setText(pelicula.getTitulo());
        txtDirector.setText(pelicula.getDirector());
        txtAno.setText(String.valueOf(pelicula.getAno()));
        txtPrecioBase.setText(String.valueOf(pelicula.getPrecioBase()));
        txtStock.setText(String.valueOf(pelicula.getStock()));

        cargarGeneros(generos, pelicula.getGenero());

        // En modo Modificar el formato no se puede cambiar: se muestra como texto.
        boolean esDvd = pelicula instanceof Dvd;
        lblFormato.setText(esDvd ? DVD : VHS);
        mostrar(lblFormato, true);
        mostrar(cmbFormatoNuevo, false);
        mostrarPanelFormato(esDvd);

        if (pelicula instanceof Dvd dvd) {
            txtRegion.setText(dvd.getRegion());
            chkIncluyeExtras.setSelected(dvd.isIncluyeExtras());
        } else if (pelicula instanceof Vhs vhs) {
            cmbEstadoCinta.setValue(vhs.getEstadoCinta());
            chkColeccionista.setSelected(vhs.isEsEdicionColeccionista());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onCambiarFormato(ActionEvent event) {
        mostrarPanelFormato(DVD.equals(cmbFormatoNuevo.getValue()));
    }

    @FXML
    private void onGuardar(ActionEvent event) {
        Pelicula datos;
        try {
            datos = construirPelicula();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Año, precio base y stock deben ser números válidos.");
            return;
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
            return;
        }

        try {
            if (esNueva()) {
                repository.guardar(datos);
            } else {
                repository.actualizar(datos);
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar la película: " + e.getMessage());
            return;
        }

        guardado = true;
        cerrar();
    }

    @FXML
    private void onCancelar(ActionEvent event) {
        cerrar();
    }

    private boolean esNueva() {
        return pelicula == null;
    }

    private boolean esDvdSeleccionado() {
        if (esNueva()) {
            return DVD.equals(cmbFormatoNuevo.getValue());
        }
        return pelicula instanceof Dvd;
    }

    /**
     * Lee los campos y crea el objeto. Las validaciones de cada campo (vacío,
     * rango de año, precio > 0, etc.) las hacen los setters del modelo y lanzan
     * IllegalArgumentException con un mensaje que se muestra al usuario.
     */
    private Pelicula construirPelicula() {
        int id = esNueva() ? 0 : pelicula.getId();
        String titulo = txtTitulo.getText();
        String director = txtDirector.getText();
        Genero genero = cmbGenero.getValue();
        if (genero == null) {
            throw new IllegalArgumentException("Seleccione un género.");
        }
        int ano = Integer.parseInt(txtAno.getText().trim());
        double precioBase = Double.parseDouble(txtPrecioBase.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());

        if (esDvdSeleccionado()) {
            return new Dvd(id, titulo, ano, precioBase, stock, director, genero,
                    txtRegion.getText(), chkIncluyeExtras.isSelected());
        }
        if (cmbEstadoCinta.getValue() == null) {
            throw new IllegalArgumentException("Seleccione el estado de la cinta.");
        }
        return new Vhs(id, titulo, ano, precioBase, stock, director, genero,
                cmbEstadoCinta.getValue(), chkColeccionista.isSelected());
    }

    private void cargarGeneros(List<Genero> generos, Genero actual) {
        cmbGenero.setItems(FXCollections.observableArrayList(generos));
        for (Genero g : generos) {
            if (g.getId() == actual.getId()) {
                cmbGenero.setValue(g);
                return;
            }
        }
    }

    private void mostrarPanelFormato(boolean esDvd) {
        mostrar(panelDvd, esDvd);
        mostrar(panelVhs, !esDvd);
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void cerrar() {
        Stage stage = (Stage) txtTitulo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
