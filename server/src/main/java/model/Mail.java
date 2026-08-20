package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents an email message with details such as sender, recipients, date, subject, and content.
 * This class implements {@link Serializable} to allow serialization for storage or transmission.
 */
public class Mail implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String from;
    private ArrayList<String> recipients;
    private Date date;
    private String subject;
    private String content;

    /**
     * Default constructor.
     * Creates an empty Mail object.
     */
    public Mail(){
        this.id = UUID.randomUUID().toString();
    }

    /**
     * Constructs a Mail object with the specified details.
     *
     * @param from       the sender's email address
     * @param recipients the list of recipients
     * @param date       the date the email was sent
     * @param subject    the subject of the email
     * @param content    the content of the email
     */
    public Mail(String from, ArrayList<String> recipients, Date date, String subject, String content) {
        this.id = UUID.randomUUID().toString();
        this.from = from;
        this.recipients = recipients;
        this.date = date;
        this.subject = subject;
        this.content = content;
    }

    /**
     * Copy constructor.
     * Creates a new Mail object by copying the details from another Mail object.
     *
     * @param mail the Mail object to copy
     */
    public Mail(Mail mail){
        this.id = mail.getId();
        this.from = mail.getFrom();
        this.recipients = new ArrayList<String>(mail.getRecipients()) ;
        this.date = mail.getDate();
        this.subject = mail.getSubject();
        this.content = mail.getContent();
    }

    public String getId() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        return id;
    }

    public void setId(String id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    /**
     * Gets the sender's email address.
     *
     * @return the sender's email address
     */
    public String getFrom() {
        return from;
    }

    /**
     * Sets the sender's email address.
     *
     * @param from the sender's email address
     */
    public void setFrom(String from) {
        this.from = from;
    }

    /**
     * Gets the list of recipients.
     *
     * @return the list of recipients
     */
    public ArrayList<String> getRecipients() {
        return recipients;
    }

    /**
     * Sets the list of recipients.
     *
     * @param to the list of recipients
     */
    public void setRecipients(ArrayList<String> to) {
        this.recipients = to;
    }

    /**
     * Gets the date the email was sent.
     *
     * @return the date the email was sent
     */
    public Date getDate() {
        return date;
    }

    /**
     * Sets the date the email was sent.
     *
     * @param date the date the email was sent
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * Gets the subject of the email.
     *
     * @return the subject of the email
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Sets the subject of the email.
     *
     * @param subject the subject of the email
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Gets the content of the email.
     *
     * @return the content of the email
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the content of the email.
     *
     * @param content the content of the email
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Returns a string representation of the Mail object.
     *
     * @return a string representation of the Mail object
     */
    @Override
    public String toString() {
        return "Mail{" +
                "id='" + id + '\'' +
                ", from='" + from + '\'' +
                ", recipients='" + recipients + '\'' +
                ", date=" + date +
                ", subject='" + subject + '\'' +
                ", content='" + content + '\'' +
                '}';
    }
}
