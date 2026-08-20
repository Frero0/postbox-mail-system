package model;

import org.junit.jupiter.api.Test;
import utils.InboxType;

import static org.junit.jupiter.api.Assertions.*;

class InboxTest {
    @Test
    void preservesItsDeclaredTypeAndSupportsFrontInsertion() {
        Inbox inbox = new Inbox(InboxType.RECEIVED);
        Mail first = new Mail();
        Mail newest = new Mail();

        inbox.addMail(first);
        inbox.addMailFirst(newest);

        assertEquals(InboxType.RECEIVED, inbox.getType());
        assertSame(newest, inbox.getMailList().getFirst());
    }

    @Test
    void observableListConstructorKeepsTheType() {
        Inbox inbox = new Inbox(javafx.collections.FXCollections.observableArrayList(), InboxType.SENT);
        assertEquals(InboxType.SENT, inbox.getType());
    }
}
