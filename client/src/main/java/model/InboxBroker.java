package model;

import utils.InboxType;

import java.util.ArrayList;
import java.util.Date;

/**
 * This class keep all the possible inboxes
 * */
public class InboxBroker{
    static private Inbox received = new Inbox(InboxType.RECEIVED);
    static private Inbox sent = new Inbox(InboxType.SENT);

    public static Inbox getReceived() {
        return received;
    }

    public static void setReceived(Inbox received) {
        InboxBroker.received = received;
    }

    public static Inbox getSent() {
        return sent;
    }

    public static void setSent(Inbox sent) {
        InboxBroker.sent = sent;
    }

    public static void flush(){
        received = new Inbox(InboxType.RECEIVED);
        sent = new Inbox(InboxType.SENT);
    }
}
