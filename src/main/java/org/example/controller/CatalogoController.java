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
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Model.Dvd;
import org.example.Model.Genero;
import org.example.Model.Pelicula;
import org.example.dao.PeliculaRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class CatalogoController {

    private static final String TODOS = "Todos";
    private static final String DVD = "DVD";
    private static final String VHS = "VHS";
    private static final DecimalFormat FORMATO_PRECIO = crearFormatoPrecio();

    @FXML private TableView<Pelicula> tablaPeliculas;
    @FXML private TableColumn<Pelicula, Integer> colCodigo;
    @FXML private TableColumn<Pelicula, String> colTitulo;
    @FXML private TableColumn<Pelicula, String> colDirector;
    @FXML private TableColumn<Pelicula, String> colGenero;
    @FXML private TableColumn<Pelicula, Integer> colAno;
    @FXML private TableColumn<Pelicula, Integer> colStock;
    @FXML private TableColumn<Pelicula, Double> colPrecio;
    @FXML private TableColumn<Pelicula, String> colFormato;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFormato;
    @FXML private Label lblEstado;

    private final ObservableList<Pelicula> peliculas = FXCollections.observableArrayList();
    private final FilteredList<Pelicula> peliculasFiltradas = new FilteredList<>(peliculas, p -> true);

    // El controlador solo conoce el Repository, nunca el DAO ni la base de datos.
    private PeliculaRepository repository;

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

        // El valor sigue siendo un Double (la columna ordena por número);
        // solo cambia cómo se muestra: 14000.0 -> $14.000
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double precio, boolean vacia) {
                super.updateItem(precio, vacia);
                setText(vacia || precio == null ? null : FORMATO_PRECIO.format(precio));
            }
        });

        tablaPeliculas.setItems(peliculasFiltradas);

        cmbFormato.setItems(FXCollections.observableArrayList(TODOS, DVD, VHS));
        cmbFormato.setValue(TODOS);

        // Búsqueda en tiempo real: cada vez que cambia el texto se vuelve a filtrar.
        txtBuscar.textProperty().addListener((obs, textoAnterior, textoNuevo) -> aplicarFiltros());

        actualizarEstado();
    }

    public void setRepository(PeliculaRepository repository) {
        this.repository = repository;
        cargarPeliculas();
    }

    @FXML
    private void onFiltrarFormato(ActionEvent event) {
        aplicarFiltros();
    }

    @FXML
    private void onAgregar(ActionEvent event) {
        abrirFormulario(null);
    }

    @FXML
    private void onModificar(ActionEvent event) {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una película de la tabla para modificar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar(ActionEvent event) {
        Pelicula seleccionada = tablaPeliculas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione una película de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Está seguro de eliminar \"" + seleccionada.getTitulo() + "\"?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminar(seleccionada.getId());
            peliculas.remove(seleccionada);
            actualizarEstado();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Película eliminada correctamente.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar la película: " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiar(ActionEvent event) {
        txtBuscar.clear();
        cmbFormato.setValue(TODOS);
        tablaPeliculas.getSelectionModel().clearSelection();
        aplicarFiltros();
    }

    @FXML
    private void onActualizar(ActionEvent event) {
        cargarPeliculas();
    }

    /**
     * Abre la ventana del formulario. Si pelicula es null se abre en modo "Agregar",
     * si no, en modo "Modificar" con los datos de la película seleccionada.
     */
    private void abrirFormulario(Pelicula pelicula) {
        List<Genero> generos;
        try {
            generos = repository.listarGeneros();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar los géneros: " + e.getMessage());
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormularioPeliculaView.fxml"));
            Parent root = loader.load();

            FormularioPeliculaController formulario = loader.getController();
            String titulo;
            if (pelicula == null) {
                formulario.nuevaPelicula(generos, repository);
                titulo = "Cult Classics 2049 - Agregar Película";
            } else {
                formulario.setPelicula(pelicula, generos, repository);
                titulo = "Cult Classics 2049 - Modificar Película";
            }

            Stage stage = new Stage();
            stage.setTitle(titulo);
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

    /**
     * Combina los dos filtros en un solo predicado: el texto (título o director)
     * y el formato del ComboBox. Si se aplicaran por separado, uno borraría al otro.
     */
    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String formato = cmbFormato.getValue();

        peliculasFiltradas.setPredicate(p -> {
            boolean coincideTexto = texto.isEmpty()
                    || p.getTitulo().toLowerCase().contains(texto)
                    || p.getDirector().toLowerCase().contains(texto);
            boolean coincideFormato = formato == null || formato.equals(TODOS)
                    || formatoDe(p).equals(formato);
            return coincideTexto && coincideFormato;
        });
        actualizarEstado();
    }

    private void cargarPeliculas() {
        if (repository == null) {
            return;
        }
        try {
            List<Pelicula> lista = repository.listarTodas();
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

    private static DecimalFormat crearFormatoPrecio() {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        return new DecimalFormat("$#,##0", simbolos);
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
