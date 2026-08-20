package service;

import utils.Constants;
import com.google.gson.Gson;
import model.ClientDetails;
import model.Console;
import model.Session;
import org.tinylog.Logger;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


/**
 * Service for managing login and logout operations.
 * Handles a server socket to accept client connections and process login, logout, and update requests.
 */
public class LoginLogoutService implements Runnable {
    private volatile boolean running = true;
    private volatile ServerSocket serverSocket;
    /**
     * The active session shared across the application.
     */
    private final Session session = Session.getInstance();
    /**
     * List of allowed emails for login.
     */
    private final Set<String> allowedEmails = new HashSet<>();
    /**
     * Concurrent map to manage client connections.
     */
    private final ConcurrentHashMap<String, ClientDetails> clientSockets = Session.getInstance().getClientSockets();

    /**
     * Method executed when the thread associated with the service starts.
     * Initializes the server socket and handles client connections.
     */
    @Override
    public void run() {
        loadAllowedEmails();
        try {
            serverSocket = new ServerSocket(Constants.LOGIN_PORT);
        } catch (IOException e) {
            Logger.error(e, "Unable to start login service");
            return;
        }
        Logger.info("Login - Logout Service online on port: " + Constants.LOGIN_PORT);

        while (running) {
            Socket socket;
            try {
                socket = serverSocket.accept();
            } catch (IOException e) {
                if (running) {
                    Logger.error(e, "Login service accept failed");
                }
                break;
            }
            Thread.ofVirtual().name("login-request").start(() -> handleClient(socket));
        }
    }

    public void shutdown() {
        running = false;
        closeServerSocket();
    }

    private void closeServerSocket() {
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                Logger.warn("Unable to close login server socket: {}", e.getMessage());
            }
        }
    }

    /**
     * Loads allowed emails from a JSON file.
     */
    private void loadAllowedEmails() {
        String filePath = "data/availablemail.json";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            Gson gson = new Gson();
            String[] emails = gson.fromJson(reader, String[].class);
            for (String email : emails) {
                allowedEmails.add(email.trim().toLowerCase());
            }
            Logger.info("Loaded {} allowed emails from {}", allowedEmails.size(), filePath);
        } catch (IOException e) {
            Logger.error("Error loading allowed emails from {}: {}", filePath, e.getMessage());
        }
    }

    /**
     * Checks if an email is included in the list of allowed emails.
     *
     * @param email The email to verify.
     * @return true if the email is allowed, false otherwise.
     */
    public boolean isEmailInDefaultList(String email) {
        return allowedEmails.contains(email.trim().toLowerCase());
    }

    /**
     * Handles a client connection.
     *
     * @param socket The client connection socket.
     */
    private void handleClient(Socket socket) {
        try (socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
            String message = reader.readLine();
            if (message != null) {
                processMessage(message, writer, socket);
            }
        } catch (IOException e) {
            Logger.error("Unable to handle login service client: {}", e.getMessage());
        }
    }

    /**
     * Processes a message received from a client.
     *
     * @param message The received message.
     * @param writer  The output stream to send responses to the client.
     * @param socket  The client connection socket.
     */
    private void processMessage(String message, PrintWriter writer, Socket socket) {
        String[] parts = message.split(":", 4);
        if (parts.length < 2) {
            writer.println("ERROR: Invalid request.");
            return;
        }

        String action = parts[0];
        String email = parts[1].trim();

        if (!isValidEmail(email)) {
            writer.println("ERROR: Invalid email address.");
            return;
        }

        if ("LOGIN".equalsIgnoreCase(action)) {
            if (parts.length < 3) {
                writer.println("ERROR: Missing callback port.");
                return;
            }
            if (!isEmailInDefaultList(email)) {
                writer.println("ERROR: This address is not registered.");
                Logger.warn("Rejected login for unregistered address: {}", email);
                return;
            }
            Integer callbackPort = parsePort(parts[2]);
            if (callbackPort == null) {
                writer.println("ERROR: Invalid callback port.");
                return;
            }
            clientSockets.put(email, new ClientDetails(socket, "login", callbackPort));
            session.addOnlineUser(email);
            writer.println("OK");
            Logger.info("LOGIN: User added -> {}", email);
            Console.getInstance().writeToConsole("LOGIN: User connected -> " + email);

        } else if ("LOGOUT".equalsIgnoreCase(action)) {
            session.removeOnlineUser(email);
            clientSockets.remove(email);
            writer.println("OK");
            Console.getInstance().writeToConsole("LOGOUT: User disconnected -> " + email);
            Logger.info("LOGOUT: User removed -> {}", email);
        } else if ("UPDATE".equalsIgnoreCase(action)) {
            if (parts.length < 4 || !isEmailInDefaultList(email)) {
                writer.println("ERROR: Invalid update request.");
                return;
            }
            Integer callbackPort = parsePort(parts[2]);
            Long timestamp = parseLong(parts[3]);
            if (callbackPort == null || timestamp == null) {
                writer.println("ERROR: Invalid update request.");
                return;
            }
            Date date = new Date(timestamp);
            clientSockets.put(email, new ClientDetails(socket, "update", callbackPort));
            session.addOnlineUser(email);
            new MailSender().updateSingleUser(email, date);
            writer.println("OK");

        } else {
            writer.println("ERROR: Unknown action.");
            Logger.warn("Unknown login service request: {}", message);
        }

    }

    /**
     * Verifies if an email is valid.
     *
     * @param email The email to verify.
     * @return true if the email is valid, false otherwise.
     */
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private Integer parsePort(String value) {
        try {
            int port = Integer.parseInt(value);
            return port > 0 && port <= 65_535 ? port : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
