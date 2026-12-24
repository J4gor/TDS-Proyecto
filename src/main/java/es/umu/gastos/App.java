package es.umu.gastos;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/es/umu/gastos/vista/main-view.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("Gestión de gastos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}