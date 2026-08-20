package dataAccess;

import utils.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import model.Console;
import model.Mail;
import org.tinylog.Logger;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class MailServerPersistence {
    private static final Map<String, ReadWriteLock> FILE_LOCKS = new ConcurrentHashMap<>();
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .setDateFormat(Constants.JSON_DATE_FORMAT)
            .create();
    private final Path inboxDirectory;

    public MailServerPersistence() {
        this(Path.of(Constants.INBOX_DIRECTORY_PATH));
    }

    public MailServerPersistence(Path inboxDirectory) {
        this.inboxDirectory = Objects.requireNonNull(inboxDirectory);
    }

    private ReadWriteLock getLock(String fileName) {
        return FILE_LOCKS.computeIfAbsent(fileName, key -> new ReentrantReadWriteLock());
    }

    /**
     * Add the new mail to every recipient inbox
     * @param mail the mail to be added
     */
    public void addToInboxes(Mail mail){
        for(String recipient : mail.getRecipients()){
            Path path = inboxPath(recipient);
            Lock writeLock = getLock(path.toString()).writeLock();
            writeLock.lock();
            try {
                ArrayList<Mail> inbox = getInbox(recipient);
                boolean alreadyStored = inbox.stream()
                        .anyMatch(existing -> Objects.equals(existing.getId(), mail.getId()));
                if (!alreadyStored) {
                    inbox.add(mail);
                }
                saveInbox(inbox, recipient);
            } finally {
                writeLock.unlock();
            }
        }
    }

    /**
     * Get the inbox identified by the email
     * @param email the email that identify the inbox
     * @return ArrayList of Mail
     */
    public ArrayList<Mail> getInbox(String email)  {
        Path path = inboxPath(email);

        ReadWriteLock rwl = getLock(path.toString());
        Lock readLock = rwl.readLock();

        Mail[] targetArray;
        readLock.lock();
        try {
            ensureInboxFile(path);
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                targetArray = GSON.fromJson(reader, Mail[].class);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read inbox " + email, e);
        } finally {
            readLock.unlock();
        }

        if(targetArray != null && targetArray.length > 0){
            Arrays.sort(targetArray,(o1, o2) -> o2.getDate().compareTo(o1.getDate()));
            return new ArrayList<>(Arrays.asList(targetArray));
        }else{
            return new ArrayList<>();
        }

    }

    /**
     * Get the inbox identified by the email filter the email with the provided date
     * @param email the email that identify the inbox
     * @param date the date after witch the inbox will be filtered
     * @return
     */
    public ArrayList<Mail> getInboxAfterDate(String email, Date date)  {
        ArrayList<Mail> targetArray = getInbox(email);
        //remove the mail sent before a date
        targetArray.removeIf(mail -> mail.getDate().before(date));
        targetArray.removeIf(mail -> mail.getDate().equals(date));
        return targetArray;
    }

    /**
     * Save the provided inbox over the older one
     * @param mails ArrayList of Mail to be saved
     * @param email the email that identify the inbox
     */
    public void saveInbox(ArrayList<Mail> mails, String email)  {
        Path path = inboxPath(email);

        ReadWriteLock rwl = getLock(path.toString());
        Lock writeLock = rwl.writeLock();

        writeLock.lock();
        try {
            Files.createDirectories(path.getParent());
            Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                GSON.toJson(mails, writer);
            }
            try {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to write inbox " + email, e);
        } finally {
            writeLock.unlock();
        }
    }

    public boolean deleteEmail(String user, String id){
        Path path = inboxPath(user);
        Lock writeLock = getLock(path.toString()).writeLock();
        writeLock.lock();
        try {
            ArrayList<Mail> inbox = getInbox(user);
            boolean removed = inbox.removeIf(mail -> Objects.equals(mail.getId(), id));
            if (removed) {
                saveInbox(inbox,user);
            }
            return removed;
        } finally {
            writeLock.unlock();
        }
    }

    private Path inboxPath(String email) {
        return inboxDirectory.resolve("INBOX_" + email.toLowerCase(Locale.ROOT)
                + Constants.INBOX_FILE_EXTENSION);
    }

    private void ensureInboxFile(Path path) throws IOException {
        Files.createDirectories(path.getParent());
        if (Files.notExists(path)) {
            Files.writeString(path, "[]", StandardCharsets.UTF_8);
            Logger.info("Created inbox file {}", path);
            Console.getInstance().writeToConsole("Created inbox for " + path.getFileName());
        }
    }
}
