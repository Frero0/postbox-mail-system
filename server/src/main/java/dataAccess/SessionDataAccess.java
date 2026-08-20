package dataAccess;

import utils.Constants;
import com.google.gson.Gson;
import model.Console;
import model.Session;
import org.tinylog.Logger;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;


public class SessionDataAccess {
    Session session = Session.getInstance();

    /**
     * Load the available mail (registered user)
     */
    public void loadAvailableEmail() {
        Gson gson = new Gson();
        try (BufferedReader br = new BufferedReader(new FileReader(Constants.AVAILABLE_MAIL_PATH))) {
            String[] addresses = gson.fromJson(br, String[].class);
            if (addresses == null) {
                throw new IllegalStateException("The available-address file is empty.");
            }
            for (String email : addresses) {
                session.addAvailableMailAddress(email);
            }
        } catch (FileNotFoundException e) {
            Logger.error("File not found: " + Constants.AVAILABLE_MAIL_PATH);
            throw new IllegalStateException("Missing registered-address file", e);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read registered addresses", e);
        }
        Console.getInstance().writeToConsole("Loaded available mail addresses");
    }
}
