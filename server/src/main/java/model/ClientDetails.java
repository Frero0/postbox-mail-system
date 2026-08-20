package model;

import java.net.Socket;

/**
 * Represents details about a connected client, including its socket, IP address, port, and connection reason.
 * This class is used to manage and track individual client connections, storing essential metadata
 * about each connection.
 */
public class ClientDetails {
    /**
     * The socket associated with the client connection.
     */
    /**
     * The IP address of the client.
     */
    private final String ipAddress;
    /**
     * The port number used by the client for the connection.
     */
    private final int port;
    /**
     * The reason or context for the client's connection.
     */
    private String reason;

    /**
     * Constructs a new ClientDetails instance with the specified parameters.
     *
     * @param socket the socket associated with the client connection.
     * @param reason the reason or context for the client's connection.
     * @param port   the port number used by the client for the connection.
     */
    public ClientDetails(Socket socket, String reason, int port) {
        this.ipAddress = socket.getInetAddress().getHostAddress();
        this.port = port;
        this.reason = reason;
    }

    /**
     * Gets the socket associated with the client connection.
     *
     * @return the client socket.
     */
    /** Gets the IP address of the client. */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * Gets the port number used by the client.
     *
     * @return the client's port number.
     */
    public int getPort() {
        return port;
    }

    /**
     * Sets the reason or context for the client's connection.
     *
     * @param reason the reason for the connection.
     */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /**
     * Returns a string representation of the client details.
     *
     * @return a string representation of the ClientDetails object.
     */
    @Override
    public String toString() {
        return "ClientDetails{" +
                "ipAddress='" + ipAddress + '\'' +
                ", port=" + port +
                ", reason='" + reason + '\'' +
                '}';
    }

    /**
     * Gets the reason or context for the client's connection.
     *
     * @return the connection reason.
     */
    public String getReason() {
        return reason;
    }
}
