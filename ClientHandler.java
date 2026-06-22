package server;

import java.io.*;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * ClientHandler — runs in its own thread for each connected client.
 * Pure networking logic; zero JavaFX imports.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter  out;
    private String username;

    // Injected callbacks (no direct coupling to TCPServer statics needed)
    private final Consumer<String>          broadcastFn;
    private final Consumer<ClientHandler>   removeFn;
    private final Supplier<List<String>>    getUsersFn;
    private final Consumer<String>          logFn;

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public ClientHandler(Socket socket,
                         Consumer<String>        broadcastFn,
                         Consumer<ClientHandler> removeFn,
                         Supplier<List<String>>  getUsersFn,
                         Consumer<String>        logFn) throws IOException {

        this.socket      = socket;
        this.broadcastFn = broadcastFn;
        this.removeFn    = removeFn;
        this.getUsersFn  = getUsersFn;
        this.logFn       = logFn;

        in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        // First line sent by client is the username (may be blank → read-only)
        username = in.readLine();
        if (username == null || username.isBlank()) {
            username = "Anonymous";
            out.println("[SERVER] You are in READ-ONLY MODE.");
        } else {
            out.println("[SERVER] Welcome, " + username + "!");
            broadcastFn.accept("[SERVER] " + username + " joined the chat.");
        }
        logFn.accept("Welcome " + username + " — " + socket.getInetAddress());
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = in.readLine()) != null) {

                // READ-ONLY users cannot send messages
                if (username.equals("Anonymous")) {
                    out.println("[SERVER] You are in READ-ONLY MODE. Cannot send messages.");
                    continue;
                }

                // ── Command: allUsers ──────────────────────────────
                if (message.equalsIgnoreCase("allUsers")) {
                    StringBuilder sb = new StringBuilder("[SERVER] Connected users:\n");
                    for (String u : getUsersFn.get()) {
                        sb.append("  • ").append(u).append("\n");
                    }
                    out.println(sb.toString().trim());
                    continue;
                }

                // ── Command: bye / end ─────────────────────────────
                if (message.equalsIgnoreCase("bye") ||
                    message.equalsIgnoreCase("end")) {
                    out.println("[SERVER] Goodbye, " + username + "!");
                    broadcastFn.accept("[SERVER] " + username + " left the chat.");
                    break;
                }

                // ── Normal message — broadcast with timestamp ──────
                String formatted = "[" + LocalTime.now().format(TIME_FMT) + "] "
                        + username + ": " + message;
                broadcastFn.accept(formatted);
                logFn.accept(formatted);
            }
        } catch (IOException e) {
            logFn.accept("Connection lost: " + username);
        } finally {
            removeFn.accept(this);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public void sendMessage(String msg) {
        out.println(msg);
    }

    public String getUsername() {
        return username;
    }
}
