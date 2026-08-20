// SessionControl.java
package service;

import dataAccess.InboxSerialDataAccess;
import dataAccess.SessionSerialDataAccess;
import model.*;
import org.tinylog.Logger;
import utils.Constants;
import utils.InboxType;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Date;
import java.util.NoSuchElementException;

/**
 * Controls the user session, managing login, logout, and session persistence.
 * Handles server communication and manages active user state and data synchronization.
 */
public class SessionControl {
    /**
     * Current logged-in user.
     */
    private static UserProperty currentUser;
    /**
     * Path to the serialized active session file.
     */
    private final String filepath = Constants.sessionDirectory + "/active_session" + Constants.serialExtension;
    /**
     * Gets the current user.
     *
     * @return The currently logged-in user.
     * @throws IllegalStateException if no user is logged in.
     */
    public static UserProperty getCurrentUser() {
        if (currentUser == null) {
            Logger.error("No user is currently logged in!");
            throw new IllegalStateException("No user is currently logged in.");
        }
        return currentUser;
    }

    public static boolean hasCurrentUser() {
        return currentUser != null;
    }

    /**
     * Sets the current user.
     *
     * @param currentUser The user to set as the current user.
     */
    public static void setCurrentUser(UserProperty currentUser) {
        SessionControl.currentUser = currentUser;
    }

    /**
     * Checks if there is an active session file.
     *
     * @return true if an active session exists, false otherwise.
     */
    public boolean checkForActiveSession() {
        File sessionFile = new File(filepath);
        return sessionFile.exists();
    }

    /**
     * Loads the user session from the serialized session file.
     */
    public void loadSession() {
        SessionSerialDataAccess sessionDataAccess = new SessionSerialDataAccess();
        User user = sessionDataAccess.deserializeActiveUser();
        if (user != null) {
            currentUser = new UserProperty(user.getUsername(), /*user.getPassword(),*/ user.getEmail());
            Logger.info("Loaded local session for {}", user.getEmail());
        } else {
            Logger.warn("No active local session was found");
        }
    }

    /**
     * Saves the current user session to a serialized file.
     */
    public void saveSession() {
        if (currentUser != null) {
            File sessionDir = new File(Constants.sessionDirectory);
            if (!sessionDir.exists() && !sessionDir.mkdirs()) {
                Logger.error("Error creating session directory - mkdirs() failed.");
                return;
            }

            SessionSerialDataAccess sessionDataAccess = new SessionSerialDataAccess();
            sessionDataAccess.serializeActiveUser(currentUser.ToUser());
            Logger.info("Saved local session for {}", currentUser.getEmail());
        } else {
            Logger.warn("No current user to save");
        }
    }

    /**
     * Notifies the server of a user login.
     */
    public static void notifyServerLogin() {
        Socket socket = null;
        PrintWriter writer = null;
        BufferedReader reader = null;
        UserProperty currentUser = getCurrentUser();
        if (currentUser == null) {
            Logger.warn("Nessun utente attivo da notificare al server.");
            return;
        }

        try {
            socket = new Socket(Constants.SERVER_IP, Constants.SERVER_LOGIN_PORT);
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String message = "LOGIN:" + currentUser.getEmail() + ":" + MailReceiver.getPort();
            writer.println(message);
            Logger.info("Sent login request for {}", currentUser.getEmail());

            // Leggi la risposta del server
            String response = reader.readLine();
            if (!"OK".equals(response)) {
                Logger.error("The server rejected the login request: {}", response);
                String detail = response != null && response.startsWith("ERROR:")
                        ? response.substring("ERROR:".length()).trim()
                        : "The server returned an invalid response.";
                throw new IllegalStateException(detail);
            }

            Logger.info("Server confirmed login for {}", currentUser.getEmail());
            new SessionControl().saveSession();

            Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.CONNECTED);
        } catch (IOException e) {
            Logger.error("Unable to notify the server about login: {}", e.getMessage());
            Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.DISCONNECTED);
            throw new IllegalStateException("The mail server is offline. Start the server and try again.", e);
        } finally {
            if(socket != null) {
                try {
                    socket.close();
                } catch (IOException e) {
                    Logger.warn("Unable to close login socket: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * Notifies the server of the user's online status.
     */
    public static void notifyOnline() {
        Socket socket = null;
        PrintWriter writer = null;
        UserProperty currentUser = getCurrentUser();
        if (currentUser == null) {
            Logger.warn("No active user to report to the server");
            return;
        }

        try {
            socket = new Socket(Constants.SERVER_IP, Constants.SERVER_LOGIN_PORT);
            writer = new PrintWriter(socket.getOutputStream(), true);

            Date date;
            try {
                date = InboxBroker.getReceived().getMailList().getFirst().getDate();
            } catch (NoSuchElementException e) {
                date = new Date(0);
            }

            String message = "UPDATE:" + currentUser.getEmail() + ":" + MailReceiver.getPort() + ":" + date.getTime();
            writer.println(message);
            Logger.info("Requested inbox update for {}", currentUser.getEmail());
            Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.CONNECTED);

        } catch (IOException e) {
            Logger.error("Unable to request an inbox update: {}", e.getMessage());
            Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.DISCONNECTED);
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException | NullPointerException e) {
                    Logger.error("Unable to close the update socket: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * Notifies the server of a user logout.
     */
    public static void notifyServerLogout() {
        Socket socket = null;
        PrintWriter writer = null;
        if (currentUser == null) {
            Logger.warn("No active user to log out");
            return;
        }

        try {
            socket = new Socket(Constants.SERVER_IP, Constants.SERVER_LOGIN_PORT);
            writer = new PrintWriter(socket.getOutputStream(), true);
            String message = "LOGOUT:" + currentUser.getEmail();
            writer.println(message);
            Logger.info("Sent logout request for {}", currentUser.getEmail());
        } catch (IOException e) {
            Logger.error("Unable to notify the server about logout: {}", e.getMessage());
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException | NullPointerException e) {
                    Logger.error("Unable to close the logout socket: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * Clears the current session and notifies the server of logout.
     */
    public void clearSession() {
        File sessionFile = new File(filepath);
        notifyServerLogout();
        if (sessionFile.exists() && !sessionFile.delete()) {
            Logger.warn("Unable to remove the local session file.");
        }
        currentUser = null;
        InboxBroker.flush();
    }

    /**
     * Saves the current email data to serialized files.
     */
    public static void saveCurrentData() {
        InboxSerialDataAccess serializer = new InboxSerialDataAccess();
        serializer.serializeEmailList(new ArrayList<>(InboxBroker.getReceived().getMailList()), InboxType.RECEIVED, SessionControl.getCurrentUser().getEmail());
        serializer.serializeEmailList(new ArrayList<>(InboxBroker.getSent().getMailList()), InboxType.SENT, SessionControl.getCurrentUser().getEmail());
    }

    /**
     * Loads previously saved email data into the inbox.
     */
    public static void loadSavedData() {
        Logger.info("LoadSavedData:" + SessionControl.getCurrentUser().getEmail());
        InboxSerialDataAccess serializer = new InboxSerialDataAccess();
        InboxBroker.flush();
        InboxBroker.getReceived().addAll(serializer.deserializeEmailList(InboxType.RECEIVED, SessionControl.getCurrentUser().getEmail()));
        InboxBroker.getSent().addAll(serializer.deserializeEmailList(InboxType.SENT, SessionControl.getCurrentUser().getEmail()));
    }
}
