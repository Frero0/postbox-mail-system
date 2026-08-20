package model;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;

public class Connection {

    public enum ConnectionStatusType {PENDING,CONNECTED,DISCONNECTED}
    public static final String[] ConnectionStatus = {"Pending", "Connected", "Disconnected"};

    private static SimpleStringProperty CurrentConnectionStatus =  new SimpleStringProperty(ConnectionStatus[0]);

    public Connection() {
        CurrentConnectionStatus =  new SimpleStringProperty(ConnectionStatus[0]);
    }

    public static SimpleStringProperty getCurrentConnectionStatusStringProperty() {
        return CurrentConnectionStatus;
    }

    public static void setCurrentConnectionStatus(ConnectionStatusType status) {
        Platform.runLater(()-> CurrentConnectionStatus.set(ConnectionStatus[status.ordinal()]));
    }

}
