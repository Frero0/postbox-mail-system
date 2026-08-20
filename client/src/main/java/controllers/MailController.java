package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.Inbox;
import model.Mail;
import model.MailProperty;
import service.MailDeletion;
import service.SessionControl;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import utils.InboxType;

/**
 * Controller for managing individual mail items.
 * Provides methods for replying, forwarding, deleting, and visualizing emails.
 */
public class MailController {

    @FXML
    private Button ReplyAllButton;
    @FXML
    private AnchorPane MailPane;
    @FXML
    private Label MailSubjectLabel;
    @FXML
    private Label MailFromLabel;
    @FXML
    private Label MailDateLabel;
    @FXML
    private Button ReplyButton;

    //SimpleObjectProperty<Mail> mail = new SimpleObjectProperty<>();
    MailProperty mailProperty;
    Mail mail;
    private MainViewController mainViewControllerReference;
    private Inbox inboxReference;

    /**
     * Initializes the controller with references to the email, main view controller, and inbox.
     * Updates the UI elements to reflect the current email's details.
     *
     * @param mail the email to be managed by this controller.
     * @param mainViewControllerReference reference to the main view controller.
     * @param inboxReference reference to the inbox containing this email.
     */
    public void initController(Mail mail, MainViewController mainViewControllerReference, Inbox inboxReference) {
        this.mainViewControllerReference = mainViewControllerReference;
        this.inboxReference = inboxReference;
        MailSubjectLabel.setText(mail.getSubject());
        MailFromLabel.setText(inboxReference.getType() == InboxType.SENT
                ? "To: " + String.join(", ", mail.getRecipients())
                : mail.getFrom());
        MailDateLabel.setText(new java.text.SimpleDateFormat("dd MMM, HH:mm").format(mail.getDate()));
        ReplyButton.setVisible(inboxReference.getType() == InboxType.RECEIVED);
        ReplyButton.setManaged(inboxReference.getType() == InboxType.RECEIVED);
        ReplyAllButton.setVisible(inboxReference.getType() == InboxType.RECEIVED);
        ReplyAllButton.setManaged(inboxReference.getType() == InboxType.RECEIVED);
        this.mailProperty = new MailProperty(mail);
        this.mail = mail;
    }

    /**
     * Handles the action of replying to the current email.
     *
     * @param actionEvent the event triggered by clicking the reply button.
     */
    public void Reply(ActionEvent actionEvent) {
        Logger.info("Reply on mail: {}");

        openNewMailWindow(mail.getFrom(), "Re: ");
    }

    /**
     * Handles the action of replying to all recipients of the current email.
     *
     * @param actionEvent the event triggered by clicking the reply-all button.
     */
    public void ReplayAll(ActionEvent actionEvent) {
        Logger.info("ReplyAll on mail: {}");

        LinkedHashSet<String> allRecipients = new LinkedHashSet<>(mail.getRecipients());
        allRecipients.add(mail.getFrom());
        allRecipients.remove(SessionControl.getCurrentUser().getEmail());

        String recipientEmails = String.join(",", allRecipients);
        openNewMailWindow(recipientEmails, "Re: ");
    }

    /**
     * Handles the action of deleting the current email.
     *
     * @param actionEvent the event triggered by clicking the delete button.
     */
    public void Delete(ActionEvent actionEvent) {
        Logger.info("Delete on mail: {}", this.mail.getSubject());

        if (inboxReference.getType() == InboxType.SENT) {
            mainViewControllerReference.RemoveMail(mail, inboxReference);
        } else if(MailDeletion.deleteMail(SessionControl.getCurrentUser().getEmail(), this.mail.getId())){
            mainViewControllerReference.RemoveMail(mail,inboxReference);
        }else{
            Logger.error("Mail deletion failed");
        }

    }

    /**
     * Handles the action of forwarding the current email.
     *
     * @param actionEvent the event triggered by clicking the forward button.
     */
    public void Forward(ActionEvent actionEvent) {
        Logger.info("Forward on mail: {}");
        openNewMailWindow("", "Fwd: ");
    }

    /**
     * Handles the action of opening the full visualization of the current email.
     *
     * @param mouseEvent the event triggered by interacting with the email pane.
     */
    public void OpenMailVisualization(MouseEvent mouseEvent) {
        Logger.info("OpenMailVisualization on mail: {}");
        mainViewControllerReference.OpenMailVisualization(mailProperty);
    }

    public void initMailView(Inbox inbox) {
        // Aggiungi la logica per caricare e visualizzare le email
        if (inbox != null && !inbox.getMailList().isEmpty()) {
            for (Mail mail : inbox.getMailList()) {
                // Logica per creare dinamicamente i nodi delle email
                MailSubjectLabel.setText(mail.getSubject());
                MailFromLabel.setText(mail.getFrom()); // Supponendo che 'Mail' abbia un campo 'from'
                Logger.info("Caricata mail con soggetto: {}", mail.getSubject());
            }
        } else {
            Logger.warn("No messages are available");
        }
    }

    /**
     * Opens the "New Mail" window, pre-populated with the given recipient emails, subject, and message content.
     *
     * @param recipientEmails the recipients to populate in the "To" field; null if none.
     */
    private void openNewMailWindow(String recipientEmails, String subjectPrefix) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/NewMail.fxml"));
            Stage stage = new Stage();
            Scene scene = new Scene(loader.load());

            NewMailController newMailController = loader.getController();

            mainViewControllerReference.getNewMessageButton().setDisable(true);

            newMailController.initController(mainViewControllerReference);

            newMailController.setRecipient(recipientEmails);
            String currentSubject = mailProperty.getSubject();
            newMailController.setSubject(currentSubject.startsWith(subjectPrefix)
                    ? currentSubject : subjectPrefix + currentSubject);
            newMailController.setMessageContent("<br><br><hr><p><strong>Original message</strong></p>"
                    + mailProperty.getContent());

            stage.setScene(scene);
            stage.setTitle("New Email");
            stage.setOnHidden(event -> mainViewControllerReference.getNewMessageButton().setDisable(false));
            stage.show();

        } catch (Exception e) {
            Logger.error("Error opening NewMail window", e);
        }
    }
}
