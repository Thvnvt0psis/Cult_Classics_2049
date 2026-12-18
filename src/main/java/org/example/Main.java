package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.CatalogoController;
import org.example.dao.PeliculaDAOJDBC;
import org.example.dao.PeliculaRepository;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/CatalogoView.fxml"));
        Parent root = loader.load();

        CatalogoController controller = loader.getController();
        controller.setRepository(new PeliculaRepository(new PeliculaDAOJDBC()));

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle("Cult Classics 2049 - Catálogo");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
