package client;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * ClientController — View layer for the client.
 * Delegates all networking to ChatClient (Model).
 */
public class ClientController implements Initializable {

    // ── FXML fields ──────────────────────────────────────────────────────────
    @FXML private TextField usernameField;
    @FXML private Button    connectButton;
    @FXML private TextArea  chatArea;
    @FXML private TextField messageField;
    @FXML private Button    sendButton;
    @FXML private Label     statusLabel;
    @FXML private Circle    statusCircle;
    @FXML private Label     modeLabel;

    // ── Model ─────────────────────────────────────────────────────────────────
    private final ChatClient   chatClient  = new ChatClient();
    private final ConfigLoader config      = new ConfigLoader();

    private String serverIp;
    private int    serverPort;
    private boolean readOnly = false;

    // ──────────────────────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        serverIp   = config.getServerIp();
        serverPort = config.getServerPort();

        sendButton.setDisable(true);
        messageField.setDisable(true);

        // Allow pressing Enter to send
        messageField.setOnAction(e -> sendMessage());
    }

    /** Called by ClientApp if command-line args override the config file. */
    public void setServerAddress(String ip, int port) {
        this.serverIp   = ip;
        this.serverPort = port;
    }

    // ── Connect ───────────────────────────────────────────────────────────────
    @FXML
    public void connect() {
        String username = usernameField.getText().trim();
        readOnly = username.isBlank();

        try {
            chatClient.connect(serverIp, serverPort, username,
                    msg -> Platform.runLater(() -> appendChat(msg)));

            // Update UI after connection
            connectButton.setDisable(true);
            usernameField.setDisable(true);

            statusLabel.setText("Online");
            statusCircle.setFill(Color.web("#a6e3a1"));

            if (readOnly) {
                modeLabel.setText("READ-ONLY MODE");
                modeLabel.setStyle("-fx-text-fill: #f38ba8;");
                sendButton.setDisable(true);
                messageField.setDisable(true);
                messageField.setPromptText("Read-only — you cannot send messages");
            } else {
                modeLabel.setText("");
                sendButton.setDisable(false);
                messageField.setDisable(false);
                messageField.requestFocus();
            }

        } catch (Exception e) {
            appendChat("[ERROR] Cannot connect to server: " + e.getMessage());
        }
    }

    // ── Send ──────────────────────────────────────────────────────────────────
    @FXML
    public void sendMessage() {
        if (readOnly) return;

        String msg = messageField.getText().trim();
        if (msg.isBlank()) return;

        chatClient.send(msg);
        messageField.clear();

        // Handle bye/end on client side too
        if (msg.equalsIgnoreCase("bye") || msg.equalsIgnoreCase("end")) {
            setOffline();
        }
    }

    // ── Close ─────────────────────────────────────────────────────────────────
    public void onClose() {
        chatClient.send("bye");
        chatClient.disconnect();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void appendChat(String msg) {
        chatArea.appendText(msg + "\n");

        // If server told us we disconnected
        if (msg.equals("[DISCONNECTED]")) setOffline();
    }

    private void setOffline() {
        statusLabel.setText("Offline");
        statusCircle.setFill(Color.web("#f38ba8"));
        sendButton.setDisable(true);
        messageField.setDisable(true);
        chatClient.disconnect();
    }
}
