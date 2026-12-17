package org.example.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Model.Dvd;
import org.example.Model.Genero;
import org.example.Model.Pelicula;
import org.example.dao.PeliculaDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogoController {

    private static final String TODOS = "Todos";
    private static final String DVD = "DVD";
    private static final String VHS = "VHS";

    @FXML private TableView<Pelicula> tablaPeliculas;
    @FXML private TableColumn<Pelicula, Integer> colCodigo;
    @FXML private TableColumn<Pelicula, String> colTitulo;
    @FXML private TableColumn<Pelicula, String> colDirector;
    @FXML private TableColumn<Pelicula, String> colGenero;
    @FXML private TableColumn<Pelicula, Integer> colAno;
    @FXML private TableColumn<Pelicula, Integer> colStock;
    @FXML private TableColumn<Pelicula, Double> colPrecio;
    @FXML private TableColumn<Pelicula, String> colFormato;
    @FXML private ComboBox<String> cmbFormato;
    @FXML private Label lblEstado;

    private final ObservableList<Pelicula> peliculas = FXCollections.observableArrayList();
    private final FilteredList<Pelicula> peliculasFiltradas = new FilteredList<>(peliculas, p -> true);

    private PeliculaDAO peliculaDAO;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        colTitulo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTitulo()));
        colDirector.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDirector()));
        colGenero.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getGenero().getNombre()));
        colAno.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getAno()));
        colStock.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStock()));
        colPrecio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularPrecioFinal()));
        colFormato.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(formatoDe(c.getValue())));

        tablaPeliculas.setItems(peliculasFiltradas);

        cmbFormato.setItems(FXCollections.observableArrayList(TODOS, DVD, VHS));
        cmbFormato.setValue(TODOS);

        actualizarEstado();
    }

    /** Se llama desde quien abre la ventana, con la implementación del DAO a usar. */
    public void setPeliculaDAO(PeliculaDAO peliculaDAO) {
        this.peliculaDAO = peliculaDAO;
        cargarPeliculas();
    }

    @FXML
    private void onFiltrarFormato(ActionEvent event) {
        String formato = cmbFormato.getValue();
        if (formato == null || formato.equals(TODOS)) {
            peliculasFiltradas.setPredicate(p -> true);
        } else {
            peliculasFiltradas.setPredicate(p -> formatoDe(p).equals(formato));
        }
        actualizarEstado();
    }

    @FXML
    private void onModificar(ActionEvent event) {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una película de la tabla para modificar.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormularioPeliculaView.fxml"));
            Parent root = loader.load();

            FormularioPeliculaController formulario = loader.getController();
            formulario.setPelicula(seleccionada, generosDelCatalogo(), peliculaDAO);

            Stage stage = new Stage();
            stage.setTitle("Cult Classics 2049 - Modificar Película");
            stage.initOwner(tablaPeliculas.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (formulario.isGuardado()) {
                cargarPeliculas();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    /** Géneros distintos presentes en el catálogo, para el combo del formulario. */
    private List<Genero> generosDelCatalogo() {
        Map<Integer, Genero> generos = new LinkedHashMap<>();
        for (Pelicula p : peliculas) {
            generos.putIfAbsent(p.getGenero().getId(), p.getGenero());
        }
        return new ArrayList<>(generos.values());
    }

    @FXML
    private void onLimpiar(ActionEvent event) {
        cmbFormato.setValue(TODOS);
        tablaPeliculas.getSelectionModel().clearSelection();
    }

    @FXML
    private void onActualizar(ActionEvent event) {
        cargarPeliculas();
    }

    private void cargarPeliculas() {
        if (peliculaDAO == null) {
            return;
        }
        try {
            List<Pelicula> lista = peliculaDAO.listarTodas();
            peliculas.setAll(lista);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar el catálogo: " + e.getMessage());
        }
        actualizarEstado();
    }

    private void actualizarEstado() {
        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        lblEstado.setText("Lista - Registros: " + peliculasFiltradas.size()
                + " - Usuario: Administrador - " + fecha);
    }

    private String formatoDe(Pelicula pelicula) {
        return pelicula instanceof Dvd ? DVD : VHS;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
