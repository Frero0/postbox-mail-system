package service;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.scene.control.Label;
import model.Connection;
import model.Mail;
import model.UserProperty;
import org.tinylog.Logger;
import utils.Constants;
import utils.RegexUtils;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

import java.net.ConnectException;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Date;

/**
 * Service responsible for sending emails.
 * Validates input fields, constructs an email, serializes it into JSON format,
 * and sends it to the server over a socket connection.
 */
public class MailSend {

    private static final int TIMEOUT_MS = 3_000;

    private final String emailUser;
    private final String recipientField;
    private final String subjectField;
    private String messageField;
    private final Label recipientError;
    private final Label subjectError;
    private String lastError = "";
    private Mail sentMail;

    /**
     * Constructs a MailSend instance with the required parameters for sending an email.
     *
     * @param newMailController the controller managing the email sending UI.
     * @param subjectField the subject of the email.
     * @param recipientField the recipient email addresses as a comma-separated string.
     * @param messageField the email's message content.
     * @param recipientError the label to display recipient-related errors.
     * @param subjectError the label to display subject-related errors.
     */
    public MailSend(String subjectField, String recipientField, String messageField,
                    Label recipientError, Label subjectError) {
        this.emailUser = SessionControl.getCurrentUser().getEmail();
        this.subjectField = subjectField;
        this.recipientField = recipientField;
        this.messageField = messageField;
        this.recipientError = recipientError;
        this.subjectError = subjectError;
    }

    /**
     * Validates the email fields, creates a Mail object, serializes it to JSON,
     * and sends it to the server.
     */
    public boolean Send() {
        ArrayList<String> recipients = validateFields();
        if (recipients == null) {
            return false;
        }

        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(Constants.SERVER_IP, Constants.SERVER_MAIL_PORT), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);

            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            if (messageField.contains("contenteditable=\"true\"")) {
                messageField = messageField.replace("contenteditable=\"true\"", "contenteditable=\"false\"");
            }

            Mail mail = new Mail(emailUser, recipients, new Date(), subjectField.trim(), messageField);

            Gson gson = new GsonBuilder()
                    .setDateFormat(Constants.JSON_DATE_FORMAT)
                    .create();

            String jsonMail = gson.toJson(mail);
            out.println(jsonMail);
            String response = in.readLine();
            if (!"OK".equals(response)) {
                lastError = response != null && response.startsWith("ERROR:")
                        ? response.substring("ERROR:".length()).trim()
                        : "The server did not accept the message.";
                return false;
            }
            sentMail = mail;
            Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.CONNECTED);
            return true;
        } catch (ConnectException e) {
            lastError = "The mail server is offline.";
            Logger.info("Unable to connect to server: {}", e.getMessage());
        } catch (IOException e) {
            lastError = "The server could not be reached. Please try again.";
            Logger.error(e, "Failed to send email");
        } catch (RuntimeException e) {
            lastError = "The message could not be prepared.";
            Logger.error(e, "Failed to prepare email");
        }
        Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.DISCONNECTED);
        return false;
    }

    private ArrayList<String> validateFields() {
        ArrayList<String> recipients = new ArrayList<>();
        if (recipientField != null) {
            for (String address : recipientField.split(",")) {
                String normalized = address.trim().toLowerCase();
                if (normalized.isEmpty() || !RegexUtils.validateEmail(normalized)) {
                    recipientError.setText("Enter valid email addresses separated by commas.");
                    recipientError.setVisible(true);
                    lastError = "Invalid recipient address.";
                    return null;
                }
                if (!recipients.contains(normalized)) {
                    recipients.add(normalized);
                }
            }
        }
        if (recipients.isEmpty()) {
            recipientError.setText("Add at least one recipient.");
            recipientError.setVisible(true);
            lastError = "A recipient is required.";
            return null;
        }
        if (subjectField == null || subjectField.trim().isEmpty()) {
            subjectError.setText("Add a subject before sending.");
            subjectError.setVisible(true);
            lastError = "A subject is required.";
            return null;
        }
        return recipients;
    }

    public String getLastError() {
        return lastError;
    }

    public Mail getSentMail() {
        return sentMail;
    }
}
