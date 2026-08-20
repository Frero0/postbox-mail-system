package service;

import utils.Constants;
import org.tinylog.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Service for managing ping requests.
 * This service listens for incoming client connections on a dedicated port and responds to "PING" messages with "PONG".
 */
public class PingService implements Runnable {
    private volatile boolean running = true;
    private volatile ServerSocket serverSocket;
    /**
     * Starts the ping service. Listens on the specified port for incoming "PING" requests and responds with "PONG".
     */
    @Override
    public void run() {
        try (ServerSocket socketServer = new ServerSocket(Constants.SERVER_PING_PORT)) {
            serverSocket = socketServer;
            Logger.info("Ping service started on port {}", Constants.SERVER_PING_PORT);

            while (running) {
                try (Socket socket = socketServer.accept();
                     BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                     PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

                    String message = reader.readLine();
                    if ("PING".equalsIgnoreCase(message)) {
                        writer.println("PONG");
                        Logger.info("Risposta PONG inviata al client.");
                    }
                } catch (Exception e) {
                    if (running) {
                        Logger.error("Error handling client ping: {}", e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            if (running) {
                Logger.error("Unable to start Ping Service: {}", e.getMessage());
            }
        }
    }

    public void shutdown() {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (Exception e) {
                Logger.warn("Unable to close ping service: {}", e.getMessage());
            }
        }
    }
}
