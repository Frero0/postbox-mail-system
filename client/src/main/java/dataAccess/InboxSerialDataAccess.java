package dataAccess;

import model.Mail;
import org.tinylog.Logger;
import utils.Constants;
import utils.InboxType;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import static utils.Constants.serialExtension;

public class InboxSerialDataAccess {

    public InboxSerialDataAccess(){
        File directory = new File(Constants.InboxDirectory);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Unable to create local inbox directory.");
        }
    }

    /**
     * Save the EmailList locally
     * @param list ArrayList of Mail to be saved
     * @param type type of Email list
     * @param user_email email of the user that identify the inbox
     */
    public void serializeEmailList(List<Mail> list, InboxType type, String userEmail) {
        String filepath = Constants.InboxDirectory + "/" + type.name() + "_" + userEmail + serialExtension;
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filepath))) {
            oos.writeObject(new ArrayList<>(list));
            Logger.info("Saved local {} inbox for {}", type, userEmail);
        } catch (IOException e) {
            Logger.error(e);
        }
    }

    /**
     * Load the email list from local file if available
     * @param type type of Email list
     * @param user_email email of the user that identify the inbox
     * @return ArrayList of Mail
     */
    public ArrayList<Mail> deserializeEmailList(InboxType type, String userEmail) {
        ArrayList<Mail> list = new ArrayList<>();
        String filepath = Constants.InboxDirectory + "/" + type.name() + "_" + userEmail + serialExtension;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filepath))) {
            Object storedValue = ois.readObject();
            if (!(storedValue instanceof List<?> storedList)
                    || !storedList.stream().allMatch(Mail.class::isInstance)) {
                throw new IOException("The local inbox has an invalid format");
            }
            storedList.stream().map(Mail.class::cast).forEach(list::add);
            Logger.info("Loaded local {} inbox for {}", type, userEmail);
        } catch (FileNotFoundException ignored) {
            // A missing cache is expected on first launch.
        } catch (ClassNotFoundException | IOException e) {
            Logger.error(e);
        }
        list.sort((o1, o2) -> o2.getDate().compareTo(o1.getDate()));
        return list;
    }
}
