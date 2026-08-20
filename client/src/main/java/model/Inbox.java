package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import utils.InboxType;

import java.io.Serializable;
import java.util.ArrayList;

public class Inbox  {

    //User User = new User();
    ObservableList<Mail> inbox;
    private InboxType type;

    //true if inbox has action listener
    private boolean actionListenerCheck = false;

    public Inbox(InboxType type) {
        this.type = type;
        inbox = FXCollections.observableArrayList();
    }

    public Inbox(ObservableList<Mail> inbox, InboxType type) {
        this.inbox = inbox;
        this.type = type;
    }

    public Inbox(ArrayList<Mail> inbox, InboxType type) {
        this.inbox = FXCollections.observableArrayList();
        this.inbox.addAll(inbox);
        this.type = type;
    }

    public ObservableList<Mail> getMailList() {
        return inbox;
    }



    public void addMail(Mail mail){
        if (!contains(mail)) {
            inbox.add(mail);
        }
    }

    public void addMailFirst(Mail mail){
        if (!contains(mail)) {
            inbox.addFirst(mail);
        }
    }

    public void addMailFirst(ArrayList<Mail> mails){
        ArrayList<Mail> unique = new ArrayList<>();
        for (Mail mail : mails) {
            if (!contains(mail) && unique.stream().noneMatch(candidate -> candidate.getId().equals(mail.getId()))) {
                unique.add(mail);
            }
        }
        inbox.addAll(0, unique);
    }

    public void removeMail(Mail mail){
        inbox.remove(mail);
    }

    public void addAll(ArrayList<Mail> mails){
        for (Mail mail : mails) {
            addMail(mail);
        }
    }

    public InboxType getType() {
        return type;
    }

    public boolean isActionListenerCheck() {
        return actionListenerCheck;
    }

    public void setActionListenerCheck(boolean actionListenerCheck) {
        this.actionListenerCheck = actionListenerCheck;
    }

    private boolean contains(Mail mail) {
        return inbox.stream().anyMatch(existing -> existing.getId().equals(mail.getId()));
    }


}
