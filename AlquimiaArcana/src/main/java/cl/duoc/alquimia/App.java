package cl.duoc.alquimia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Alquimia Arcana — Inventario de pociones");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(670);
        stage.show();
    }
}
