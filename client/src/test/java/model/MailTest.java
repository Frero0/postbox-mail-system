package model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MailTest {
    @Test
    void copyKeepsIdentityButOwnsItsRecipientList() {
        Mail original = new Mail("alice@postbox.local",
                new ArrayList<>(List.of("bob@postbox.local")), new Date(), "Hello", "<p>Body</p>");

        Mail copy = new Mail(original);
        copy.getRecipients().add("carol@postbox.local");

        assertEquals(original.getId(), copy.getId());
        assertEquals(List.of("bob@postbox.local"), original.getRecipients());
        assertEquals(2, copy.getRecipients().size());
    }
}
