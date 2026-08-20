package service;

import utils.Constants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dataAccess.MailServerPersistence;
import model.ClientDetails;
import model.Console;
import model.Mail;
import model.Session;
import org.tinylog.Logger;

import java.io.*;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Handles the process of sending emails to recipients in the system.
 * This class runs as a thread and continuously processes outgoing emails from a queue.
 */
public class MailSender implements Runnable {

    OutgoingQueue outgoingQueue = OutgoingQueue.getInstance();

    /**
     * Main execution method of the thread.
     * Continuously retrieves emails from the outgoing queue and attempts to send them.
     */
    @Override
    public void run() {
        try {
            Mail mail = outgoingQueue.take();
            boolean isSent = sendMail(mail);

            if (isSent) {
                Logger.info("Email sent successfully");
            } else {
                Logger.warn("Email not sent");
            }

        } catch (InterruptedException e) {
            Logger.warn("MailSender interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            Logger.error(e, "Error processing outgoing mail");
        }
    }

    /**
     * Sends the specified email to all its recipients.
     *
     * @param mail the email to be sent.
     * @return true if the email was successfully sent to all recipients; false otherwise.
     */
    private boolean sendMail(Mail mail) {
        Mail[] mailArray = {mail};

        boolean deliveredToEveryOnlineRecipient = true;
        for (String recipient : mail.getRecipients()) {
            ClientDetails details = Session.getInstance().getClientSockets().get(recipient);
            if (details != null) {
                try (Socket socket = new Socket()) {
                    socket.connect(new InetSocketAddress(details.getIpAddress(), details.getPort()), 3_000);
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                    Gson gson = new GsonBuilder()
                            .setDateFormat(Constants.JSON_DATE_FORMAT)
                            .create();

                    String jsonMail = gson.toJson(mailArray, Mail[].class);
                    Console.getInstance().writeToConsole("Sending mail to: " + recipient);
                    Logger.info("Sending mail to: {}", recipient);

                    out.println(jsonMail);
                } catch (IOException e) {
                    Logger.error("Unable to send mail: " + e);
                    deliveredToEveryOnlineRecipient = false;
                }
            } else {
                Logger.info("Recipient {} is offline; message remains persisted", recipient);
            }
        }
        return deliveredToEveryOnlineRecipient;
    }

    /**
     * Updates a single user's inbox by sending all emails received after a specified date.
     *
     * @param email the email address of the user to update.
     * @param date  the date to filter emails received after.
     */
    public void updateSingleUser(String email, Date date) {
        ArrayList<Mail> toSend = new MailServerPersistence().getInboxAfterDate(email, date);
        if (toSend.size() > 0) {
            ClientDetails details = Session.getInstance().getClientSockets().get(email);
            if (details == null) {
                return;
            }
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(details.getIpAddress(), details.getPort()), 3_000);
                PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                Gson gson = new GsonBuilder()
                        .setDateFormat(Constants.JSON_DATE_FORMAT)
                        .create();

                String jsonMail = gson.toJson(toSend);
                Console.getInstance().writeToConsole("Sending stored mail to: " + email);
                Logger.info("Sending stored mail to: {}", email);

                out.println(jsonMail);
            } catch (IOException e) {
                Logger.error("Unable to send stored mail: {}", e.getMessage());
            }
        }

    }
}
