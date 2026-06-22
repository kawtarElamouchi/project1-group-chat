package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;

/**
 * ClientApp — JavaFX bootstrap.
 * Accepts optional command-line arguments: <ServerIP> <Port>
 * e.g.  java TCPClient localhost 3000
 */
public class ClientApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Parse command-line args passed via Application.launch()
        List<String> args = getParameters().getRaw();

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/client.fxml"));

        Scene scene = new Scene(loader.load(), 480, 620);
        scene.getStylesheets().add(
                getClass().getResource("/client.css").toExternalForm());

        ClientController controller = loader.getController();

        // If user ran:  java TCPClient <ip> <port>
        if (args.size() >= 2) {
            controller.setServerAddress(args.get(0),
                                        Integer.parseInt(args.get(1)));
        }

        stage.setTitle("Group Chat — Client");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> controller.onClose());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
