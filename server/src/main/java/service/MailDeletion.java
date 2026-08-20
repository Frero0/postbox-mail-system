package service;

import utils.Constants;
import dataAccess.MailServerPersistence;
import model.Console;
import model.Mail;
import org.tinylog.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;

public class MailDeletion implements Runnable {
    private volatile boolean running = true;
    private volatile ServerSocket serverSocket;

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(Constants.DELETION_PORT);
        } catch (IOException e) {
            Logger.error(e, "Unable to start deletion service");
            return;
        }
        Console.getInstance().writeToConsole("MailDeletion started on port " + Constants.DELETION_PORT);
        Logger.info("MailDeletion started on port " + Constants.DELETION_PORT);

        while (running) {
            Socket clientSocket;
            try {
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                if (running) {
                    Logger.error(e, "Deletion service accept failed");
                }
                break;
            }
            Logger.info("Connection accepted by " + clientSocket.getInetAddress());

            Thread.ofVirtual().name("deletion-request").start(() -> handleClient(clientSocket));
        }
    }

    public void shutdown() {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                Logger.warn("Unable to close deletion service: {}", e.getMessage());
            }
        }
    }

    /**
     * Handle the deletion procedure
     * @param clientSocket
     */
    private void handleClient(Socket clientSocket) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            String deletionRequest = in.readLine();

            String email;
            if(deletionRequest != null) {
                if(deletionRequest.startsWith("DELETE")) {
                    String[] parts = deletionRequest.split("#", 3);
                    if (parts.length != 3) {
                        out.println("ERROR");
                        return;
                    }
                    email = parts[1].trim().toLowerCase();
                    String mailId = parts[2].trim();
                    boolean deleted = new MailServerPersistence().deleteEmail(email, mailId);
                    out.println(deleted ? "OK" : "NOT_FOUND");
                    if (deleted) {
                        Logger.info("Deleted message {} from {}", mailId, email);
                        Console.getInstance().writeToConsole("Deleted message from " + email);
                    }
                }
            }

        } catch (IOException e) {
            Logger.error("Error communicating with client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                Logger.error("Socket closing error: " + e.getMessage());
            }
        }
    }
}
