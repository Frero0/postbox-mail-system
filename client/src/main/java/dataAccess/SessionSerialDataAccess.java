// SessionSerialDataAccess.java
package dataAccess;

import model.User;
import org.tinylog.Logger;
import utils.Constants;

import java.io.*;

/**
 * Handles serialization and deserialization of the active user session.
 * Ensures persistent storage of the current user session in a serialized format.
 *
 */
public class SessionSerialDataAccess {
    /**
     * Path to the serialized active session file.
     */
    private final String filepath = Constants.sessionDirectory + "/active_session" + Constants.serialExtension;

    /**
     * Constructor that initializes the session directory if it does not exist.
     */
    public SessionSerialDataAccess() {
        File sessionDir = new File(Constants.sessionDirectory);
        if (!sessionDir.exists()) {
            if (!sessionDir.mkdirs()) {
                Logger.error("Unable to create the local session directory");
            }
        }
    }

    /**
     * Serializes the active user to a file.
     *
     * @param user The active user to serialize.
     */
    public void serializeActiveUser(User user) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
            oos.writeObject(user);
            Logger.debug("Serialized the active local session");
        } catch (IOException e) {
            Logger.error("Unable to serialize the active session: {}", e.getMessage());
        }
    }

    /**
     * Deserializes the active user from a file.
     *
     * @return The deserialized active user, or null if an error occurs.
     */
    public User deserializeActiveUser() {
        User user = null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            user = (User) ois.readObject();
            Logger.debug("Deserialized the active local session");
        } catch (IOException | ClassNotFoundException e) {
            Logger.warn("Unable to restore the active session: {}", e.getMessage());
        }
        return user;
    }
}
