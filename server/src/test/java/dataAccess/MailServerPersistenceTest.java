package dataAccess;

import model.Mail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MailServerPersistenceTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void storesSortsAndDeletesMessagesByStableId() {
        MailServerPersistence storage = new MailServerPersistence(temporaryDirectory);
        Mail older = mail("Older", new Date(1_000));
        Mail newer = mail("Newer", new Date(2_000));

        storage.addToInboxes(older);
        storage.addToInboxes(newer);

        ArrayList<Mail> inbox = storage.getInbox("bob@postbox.local");
        assertEquals(List.of("Newer", "Older"), inbox.stream().map(Mail::getSubject).toList());
        assertTrue(storage.deleteEmail("bob@postbox.local", older.getId()));
        assertEquals(1, storage.getInbox("bob@postbox.local").size());
        assertFalse(storage.deleteEmail("bob@postbox.local", "missing-id"));
    }

    @Test
    void returnsOnlyMessagesAfterTheGivenDate() {
        MailServerPersistence storage = new MailServerPersistence(temporaryDirectory);
        storage.addToInboxes(mail("Before", new Date(1_000)));
        storage.addToInboxes(mail("After", new Date(3_000)));

        assertEquals(List.of("After"), storage.getInboxAfterDate(
                "bob@postbox.local", new Date(2_000)).stream().map(Mail::getSubject).toList());
    }

    private Mail mail(String subject, Date date) {
        return new Mail("alice@postbox.local",
                new ArrayList<>(List.of("bob@postbox.local")), date, subject, "<p>Body</p>");
    }
}
