package model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.application.Platform;
import org.tinylog.Logger;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Console {
    private static Console instance;
    private StringProperty output;
    private ReadWriteLock rwl = new ReentrantReadWriteLock();
    Lock wl = rwl.writeLock();
    private Console() {
        output = new SimpleStringProperty();
    }

    public static synchronized Console getInstance() {
        if (instance == null) {
            instance = new Console();
        }
        return instance;
    }

    public StringProperty getOutputStringProperty() {
        return output;
    }

    /**
     * Write a new String in the console
     * @param toWrite the String to be written
     */
    public void writeToConsole(String toWrite) {
        Runnable append = () -> {
            wl.lock();
            try {
                String current = output.get();
                output.set((current == null || current.isBlank() ? "" : current + "\n") + toWrite);
            } finally {
                wl.unlock();
            }
        };
        if (Platform.isFxApplicationThread()) {
            append.run();
        } else {
            try {
                Platform.runLater(append);
            } catch (IllegalStateException toolkitNotStarted) {
                append.run();
            }
        }
    }
}
