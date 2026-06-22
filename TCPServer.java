package server;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.function.Consumer;

/**
 * TCPServer — pure networking model.
 * No JavaFX imports. Separation of Concerns is maintained.
 */
public class TCPServer {

    // Thread-safe list of connected clients
    private static final Vector<ClientHandler> clients = new Vector<>();

    // Callback to push log messages to the UI (or console)
    private static Consumer<String> logCallback;

    // Callback to notify UI when user list changes
    private static Consumer<List<String>> userListCallback;

    public static void setLogCallback(Consumer<String> cb)           { logCallback = cb; }
    public static void setUserListCallback(Consumer<List<String>> cb){ userListCallback = cb; }

    // -------------------------------------------------------
    //  Entry point when launched from command line (no GUI)
    // -------------------------------------------------------
    public static void main(String[] args) {
        startServer(port -> log("Server started on port " + port));
    }

    // -------------------------------------------------------
    //  Called by ServerApp (JavaFX) or main()
    // -------------------------------------------------------
    public static void startServer(Consumer<Integer> onStarted) {
        new Thread(() -> {
            try {
                int port = loadPort();
                ServerSocket serverSocket = new ServerSocket(port);
                log("Server Started — waiting for clients on port " + port + " …");
                onStarted.accept(port);

                while (true) {
                    Socket socket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(socket,
                            TCPServer::broadcast,
                            TCPServer::removeClient,
                            TCPServer::getUsernames,
                            TCPServer::log);
                    clients.add(handler);
                    notifyUserList();
                    new Thread(handler).start();
                }
            } catch (IOException e) {
                log("Server error: " + e.getMessage());
            }
        }, "ServerAcceptThread").start();
    }

    // -------------------------------------------------------
    //  Broadcast a message to ALL connected clients
    // -------------------------------------------------------
    public static void broadcast(String message) {
        for (ClientHandler c : clients) {
            c.sendMessage(message);
        }
    }

    // -------------------------------------------------------
    //  Remove a disconnected client
    // -------------------------------------------------------
    public static void removeClient(ClientHandler c) {
        clients.remove(c);
        log(c.getUsername() + " disconnected.");
        notifyUserList();
    }

    // -------------------------------------------------------
    //  Return list of connected usernames
    // -------------------------------------------------------
    public static List<String> getUsernames() {
        return clients.stream()
                .map(ClientHandler::getUsername)
                .toList();
    }

    // -------------------------------------------------------
    //  Helpers
    // -------------------------------------------------------
    private static void log(String msg) {
        if (logCallback != null) logCallback.accept(msg);
        else System.out.println(msg);
    }

    private static void notifyUserList() {
        if (userListCallback != null) userListCallback.accept(getUsernames());
    }

    private static int loadPort() throws IOException {
        Properties props = new Properties();
        // Try external config first, then classpath
        try (InputStream in = TCPServer.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in != null) props.load(in);
        }
        return Integer.parseInt(props.getProperty("server.port", "3000"));
    }
}
