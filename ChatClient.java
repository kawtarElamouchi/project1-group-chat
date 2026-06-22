package client;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * ChatClient — Model layer.
 * Handles all TCP communication. Zero JavaFX imports.
 */
public class ChatClient {

    private Socket       socket;
    private BufferedReader in;
    private PrintWriter    out;

    private boolean connected = false;

    /**
     * Connect to the server and send the username.
     * @param ip       server IP
     * @param port     server port
     * @param username username (blank = read-only mode)
     * @param onMessage callback invoked for every incoming message (on background thread)
     */
    public void connect(String ip, int port, String username,
                        Consumer<String> onMessage) throws Exception {

        socket = new Socket(ip, port);
        in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // First thing: send username (blank triggers read-only on server)
        out.println(username);

        connected = true;

        // Background reader thread
        Thread reader = new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    onMessage.accept(msg);
                }
            } catch (IOException e) {
                if (connected) onMessage.accept("[DISCONNECTED]");
            }
        }, "ClientReaderThread");
        reader.setDaemon(true);
        reader.start();
    }

    /** Send any message/command to the server. */
    public void send(String message) {
        if (out != null) out.println(message);
    }

    /** Gracefully close the connection. */
    public void disconnect() {
        connected = false;
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public boolean isConnected() { return connected; }
}
