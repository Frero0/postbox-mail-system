package service;

import model.Mail;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MailValidatorTest {
    @Test
    void normalizesAddressesAndRemovesDuplicateRecipients() {
        Mail mail = new Mail(
                " Alice@Postbox.Local ",
                new ArrayList<>(List.of("BOB@Postbox.Local", "bob@postbox.local")),
                new Date(),
                "  Hello  ",
                "<p>Hi</p>"
        );

        assertNull(MailValidator.validateAndNormalize(mail));
        assertEquals("alice@postbox.local", mail.getFrom());
        assertEquals(List.of("bob@postbox.local"), mail.getRecipients());
        assertEquals("Hello", mail.getSubject());
        assertNotNull(mail.getId());
    }

    @Test
    void rejectsMalformedMessages() {
        Mail mail = new Mail(
                "not-an-email",
                new ArrayList<>(List.of("bob@postbox.local")),
                new Date(),
                "Hello",
                ""
        );

        assertEquals("Invalid sender address.", MailValidator.validateAndNormalize(mail));
    }

    @Test
    void requiresAtLeastOneRecipientAndASubject() {
        Mail noRecipients = new Mail("alice@postbox.local", new ArrayList<>(), new Date(), "Hello", "");
        assertEquals("At least one recipient is required.", MailValidator.validateAndNormalize(noRecipients));

        Mail noSubject = new Mail("alice@postbox.local",
                new ArrayList<>(List.of("bob@postbox.local")), new Date(), " ", "");
        assertEquals("A subject is required.", MailValidator.validateAndNormalize(noSubject));
    }
}
