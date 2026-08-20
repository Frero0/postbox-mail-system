package service;

import model.Mail;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Validates and normalizes messages at the server boundary. */
public final class MailValidator {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final int MAX_SUBJECT_LENGTH = 200;
    private static final int MAX_CONTENT_LENGTH = 1_000_000;

    private MailValidator() { }

    /**
     * @return an error message, or {@code null} when the message is valid.
     */
    public static String validateAndNormalize(Mail mail) {
        if (mail == null) {
            return "Empty message.";
        }
        if (!isEmail(mail.getFrom())) {
            return "Invalid sender address.";
        }
        if (mail.getRecipients() == null || mail.getRecipients().isEmpty()) {
            return "At least one recipient is required.";
        }

        Set<String> normalized = new LinkedHashSet<>();
        for (String recipient : mail.getRecipients()) {
            if (!isEmail(recipient)) {
                return "Invalid recipient address.";
            }
            normalized.add(recipient.trim().toLowerCase(Locale.ROOT));
        }
        mail.setFrom(mail.getFrom().trim().toLowerCase(Locale.ROOT));
        mail.setRecipients(new java.util.ArrayList<>(normalized));

        if (mail.getDate() == null) {
            return "Missing message date.";
        }
        if (mail.getSubject() == null || mail.getSubject().isBlank()) {
            return "A subject is required.";
        }
        mail.setSubject(mail.getSubject().trim());
        if (mail.getSubject().length() > MAX_SUBJECT_LENGTH) {
            return "The subject is too long.";
        }
        if (mail.getContent() == null) {
            mail.setContent("");
        } else if (mail.getContent().length() > MAX_CONTENT_LENGTH) {
            return "The message body is too large.";
        }
        mail.getId();
        return null;
    }

    private static boolean isEmail(String value) {
        return value != null && EMAIL.matcher(value.trim()).matches();
    }
}
