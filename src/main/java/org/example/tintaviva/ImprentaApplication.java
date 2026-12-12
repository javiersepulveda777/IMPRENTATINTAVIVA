package org.example.tintaviva;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ImprentaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ImprentaApplication.class.getResource("/org/example/tintaviva/view/pedidos-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Administración de pedidos");
        stage.setScene(scene);
        stage.show();
    }
}
