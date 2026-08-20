package service;

import utils.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import model.Console;
import model.Mail;
import org.tinylog.Logger;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;


/**
 * Listens for incoming email messages on a specified port and processes them.
 * Emails are received in JSON format, deserialized, and added to a queue.
 */
public class MailReceiver implements Runnable {
    private volatile boolean running = true;
    private volatile ServerSocket serverSocket;

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .setDateFormat(Constants.JSON_DATE_FORMAT)
            .create();

    /**
     * Main execution method of the thread.
     * Starts a server socket to listen for incoming email connections.
     */
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(Constants.RECEIVE_PORT);
        } catch (IOException e) {
            Logger.error(e, "Unable to start mail receiver");
            return;
        }
        Console.getInstance().writeToConsole("MailReceiver started on port " + Constants.RECEIVE_PORT);
        Logger.info("MailReceiver started on port " + Constants.RECEIVE_PORT);

        while (running) {
            Socket clientSocket;
            try {
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                if (running) {
                    Logger.error(e, "Mail receiver accept failed");
                }
                break;
            }
            Logger.info("Connection accepted by " + clientSocket.getInetAddress());

            Thread.ofVirtual().name("mail-request").start(() -> handleClient(clientSocket));
        }
    }

    public void shutdown() {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                Logger.warn("Unable to close mail receiver: {}", e.getMessage());
            }
        }
    }

    /**
     * Handles communication with a single client.
     * Receives emails in JSON format, deserializes them, and adds them to a queue.
     *
     * @param clientSocket the socket connected to the client.
     */
    private void handleClient(Socket clientSocket) {
        try (clientSocket;
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            String jsonMail = in.readLine();
            if (jsonMail == null || jsonMail.isBlank()) {
                out.println("ERROR: Empty request.");
                return;
            }

            Mail mail = gson.fromJson(jsonMail, Mail.class);
            String validationError = MailValidator.validateAndNormalize(mail);
            if (validationError != null) {
                out.println("ERROR: " + validationError);
                return;
            }
            if (!model.Session.getInstance().getAvailableMailAddress().contains(mail.getFrom())) {
                out.println("ERROR: Sender is not registered.");
                return;
            }

            boolean accepted = UncheckedQueue.getInstance().offer(mail);
            if (accepted) {
                out.println("OK");
                Logger.info("Message {} accepted from {}", mail.getId(), mail.getFrom());
                Console.getInstance().writeToConsole("Accepted message from " + mail.getFrom());
            } else {
                out.println("ERROR: The server queue is full.");
                Logger.warn("Queue full: unable to accept message {}", mail.getId());
            }
        } catch (JsonParseException e) {
            Logger.warn("Rejected malformed JSON: {}", e.getMessage());
        } catch (IOException e) {
            Logger.error("Error communicating with client: " + e.getMessage());
        }
    }
}
