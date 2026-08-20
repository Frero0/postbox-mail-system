package service;

import dataAccess.MailServerPersistence;
import model.Mail;
import model.Session;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;

public class MailDigester implements Runnable {

    UncheckedQueue uncheckedQueue = UncheckedQueue.getInstance();
    OutgoingQueue outgoingQueue = OutgoingQueue.getInstance();


    /**
     * Check if the recipient of the newly received email are available
     * If the recipient is available the email will be forwarded
     * If the recipient in not available the sender will receive a message from the server
     */
    @Override
    public void run() {
        Mail uncheckedMail = null;
        try{
            uncheckedMail = uncheckedQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        if(uncheckedMail != null){
            Mail deliverable = new Mail(uncheckedMail);
            deliverable.getRecipients().clear();
            for (String recipient : uncheckedMail.getRecipients()){
                if(Session.getInstance().getAvailableMailAddress().contains(recipient)){
                    deliverable.getRecipients().add(recipient);
                }else{
                    Mail unknownMail = new Mail(
                            "mailer-daemon@postbox.local",
                            new ArrayList<>(List.of(uncheckedMail.getFrom())),
                            new java.util.Date(),
                            "Delivery failed: " + recipient,
                            "<p>Your message could not be delivered because <strong>" + recipient
                                    + "</strong> is not registered on this server.</p>"
                    );
                    outgoingQueue.put(unknownMail);
                    new MailServerPersistence().addToInboxes(unknownMail);
                }
            }
            if(!deliverable.getRecipients().isEmpty()){
                outgoingQueue.put(deliverable);
                new MailServerPersistence().addToInboxes(deliverable);
            }
        }
    }
}
