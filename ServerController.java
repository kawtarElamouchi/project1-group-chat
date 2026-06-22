package server;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.util.Callback;

import java.net.URL;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

/**
 * ServerController — View layer for the server.
 * Receives updates via callbacks from TCPServer (Model).
 */
public class ServerController implements Initializable {

    @FXML private ListView<String> userListView;
    @FXML private TextArea         logArea;
    @FXML private Label            statusLabel;

    private final ObservableList<String> userList =
            FXCollections.observableArrayList();

    private final Random random = new Random();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        userListView.setItems(userList);

        // ── Random background colors per user (Visual Distinction requirement) ──
        userListView.setCellFactory(new Callback<>() {
            @Override
            public ListCell<String> call(ListView<String> lv) {
                return new ListCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            // Deterministic-but-varied color from username hash
                            int hash = Math.abs(item.hashCode());
                            String[] palette = {
                                "#FFD6D6","#D6FFD6","#D6D6FF",
                                "#FFFACD","#D6F5FF","#FFE4B5"
                            };
                            setStyle("-fx-background-color: " +
                                     palette[hash % palette.length] + ";");
                        }
                    }
                };
            }
        });

        // ── Wire model callbacks ──────────────────────────────────────────────
        TCPServer.setLogCallback(msg ->
            Platform.runLater(() -> logArea.appendText(msg + "\n")));

        TCPServer.setUserListCallback(this::refreshUserList);

        // ── Start the server ──────────────────────────────────────────────────
        TCPServer.startServer(port ->
            Platform.runLater(() ->
                statusLabel.setText("● Listening on port " + port)));
    }

    private void refreshUserList(List<String> users) {
        Platform.runLater(() -> {
            userList.setAll(users);
        });
    }
}
