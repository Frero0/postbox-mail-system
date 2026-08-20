package model;

import javafx.application.Platform;
import javafx.collections.*;
import org.tinylog.Logger;

import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

public class Session {

    private static Session instance;
    private final HashSet<String> availableMailAddress;
    //ObservableList for interface
    private final ObservableList<String> loggedUsersObservable;
    private final ObservableList<String> availableMailObservable;

    private final ConcurrentHashMap<String, ClientDetails> clientSockets;


    private Session(){
        availableMailAddress = new HashSet<>();
        loggedUsersObservable = FXCollections.observableArrayList();
        availableMailObservable = FXCollections.observableArrayList();
        clientSockets = new ConcurrentHashMap<>();

    }

    public static synchronized Session getInstance(){
        if(instance == null){
            instance = new Session();
        }
        return instance;
    }

    public ConcurrentHashMap<String, ClientDetails> getClientSockets(){
        return clientSockets;
    }

    /**
     * Add the email to the map of the users that are available (already registered)
     * @param mailAddress
     */
    public void addAvailableMailAddress(String mailAddress){
        String normalized = mailAddress.trim().toLowerCase();
        if (availableMailAddress.add(normalized)) {
            availableMailObservable.add(normalized);
        }
    }

    /**
     * add the email to the list of the online users after checking if the email is available
     * @param mailAddress
     */
    public synchronized void addOnlineUser(String mailAddress) {

        if (!availableMailAddress.contains(mailAddress)) {
            addAvailableMailAddress(mailAddress);

        }

        if (!loggedUsersObservable.contains(mailAddress)) {
            // Observable lists bound to the dashboard must be updated on the JavaFX thread.
            Platform.runLater(() -> loggedUsersObservable.add(mailAddress));
        }
    }

    //remove online user
    public synchronized void removeOnlineUser(String mailAddress) {
            Platform.runLater(() -> loggedUsersObservable.remove(mailAddress));
            Logger.info("Removed online address: {}", mailAddress);
    }

    //recovery logged users
    public ObservableList<String> getLoggedUsersObservable() {
        return loggedUsersObservable;
    }

    //recovery available mail address
    public ObservableList<String> getAvailableMailObservable() {
        return availableMailObservable;
    }

    public HashSet<String> getAvailableMailAddress() {
        return availableMailAddress;
    }
}
