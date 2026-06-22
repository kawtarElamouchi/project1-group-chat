package server;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * ServerApp — JavaFX bootstrap.
 * Keeps main() in TCPServer clean for command-line use.
 */
public class ServerApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/server.fxml"));
        Scene scene = new Scene(loader.load(), 520, 600);
        scene.getStylesheets().add(
                getClass().getResource("/server.css").toExternalForm());
        stage.setTitle("Group Chat — Server");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
