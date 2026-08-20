package model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Date;

public class MailProperty {
    private SimpleStringProperty from = new SimpleStringProperty();
    private ObservableList<String> recipient = FXCollections.observableArrayList();
    private SimpleStringProperty date = new SimpleStringProperty();
    private SimpleStringProperty subject = new SimpleStringProperty();
    private SimpleStringProperty content = new SimpleStringProperty();

    public MailProperty(SimpleStringProperty from, ObservableList<String> recipient, SimpleStringProperty date, SimpleStringProperty subject, SimpleStringProperty content) {
        this.from = from;
        this.recipient = recipient;
        this.date = date;
        this.subject = subject;
        this.content = content;
    }

    public MailProperty(String from, ArrayList<String> recipient, String date, String subject, String content) {
        this.from.set(from);
        this.recipient.addAll(recipient);
        this.date.set(date);
        this.subject.set(subject);
        this.content.set(content);
    }

    public MailProperty(Mail mail) {
        this.from.set(mail.getFrom());
        this.recipient.addAll(mail.getRecipients());
        this.date.set(mail.getDate().toString());
        this.subject.set(mail.getSubject());
        this.content.set(mail.getContent());
    }

    public MailProperty(MailProperty mail) {
        this.from.set(mail.getFrom());
        this.recipient.addAll(mail.getRecipient());
        this.date.set(mail.getDate().toString());
        this.subject.set(mail.getSubject());
        this.content.set(mail.getContent());
    }

    public MailProperty() {

    }

    public ObservableList<String> getRecipient() {
        return recipient;
    }

    public void setTo(ObservableList<String> recipient) {
        this.recipient = recipient;
    }


    public String getFrom() {
        return from.get();
    }

    public SimpleStringProperty fromProperty() {
        return from;
    }

    public void setFrom(String from) {
        this.from.set(from);
    }


    public String getDate() {
        return date.get();
    }

    public SimpleStringProperty dateProperty() {
        return date;
    }

    public void setDate(String date) {
        this.date.set(date);
    }

    public String getSubject() {
        return subject.get();
    }

    public SimpleStringProperty subjectProperty() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject.set(subject);
    }

    public String getContent() {
        return content.get();
    }

    public SimpleStringProperty contentProperty() {
        return content;
    }

    public void setContent(String content) {
        this.content.set(content);
    }

}
