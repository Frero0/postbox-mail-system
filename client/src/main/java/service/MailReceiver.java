package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.application.Platform;
import model.InboxBroker;
import model.Mail;
import org.tinylog.Logger;
import utils.Constants;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for receiving emails through a server socket.
 * It listens for incoming connections, deserializes received JSON data into Mail objects,
 * and updates the inbox.
 */
public class MailReceiver implements Runnable {

    private static int port;

    /**
     * Retrieves the port number on which the server is listening.
     *
     * @return the port number.
     */
    public static int getPort() {
        return port;
    }

    private final Gson gson = new GsonBuilder()
            .setDateFormat(Constants.JSON_DATE_FORMAT)
            .create();

    /**
     * Starts the server socket and listens for incoming client connections.
     * For each client, a new thread is spawned to handle communication.
     */
    @Override
    public void run() {
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(0);
            port = serverSocket.getLocalPort();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Logger.info("Listening for server callbacks on port {}", port);

        while (true) {
            Socket clientSocket;
            try {
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            Logger.debug("Accepted server callback from {}", clientSocket.getInetAddress());
            Thread.ofVirtual().name("mail-callback").start(() -> handleClient(clientSocket));
        }
    }

    /**
     * Handles communication with a connected server.
     * Reads JSON-formatted email data from the server, deserializes it into Mail objects,
     * and updates the inbox through the InboxBroker.
     *
     * @param clientSocket the socket connected to the client.
     */
    private void handleClient(Socket clientSocket) {
        try (clientSocket;
             BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            String jsonMail;
            Mail[] mail;
            while ((jsonMail = in.readLine()) != null) {
                mail = gson.fromJson(jsonMail, Mail[].class);
                Logger.info("Received {} message(s) from the server", mail.length);

                Mail[] finalMail = mail;

                Platform.runLater(() -> InboxBroker.getReceived()
                        .addMailFirst(new ArrayList<>(List.of(finalMail))));

            }
        } catch (IOException e) {
            Logger.error("Error receiving a server callback: {}", e.getMessage());
        }
    }
}
