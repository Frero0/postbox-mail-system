package controllers;

import app.App;
import dataAccess.InboxSerialDataAccess;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.web.HTMLEditor;
import javafx.stage.Stage;
import model.InboxBroker;
import model.Mail;
import service.MailSend;
import service.SessionControl;
import org.tinylog.Logger;
import utils.Callback;
import utils.InboxType;
import utils.RegexUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

/**
 * Controller for creating and sending new emails.
 * Manages the UI and logic for drafting, validating, and sending emails.
 */
public class NewMailController implements Callback {
    @FXML
    private Label mail_error;
    @FXML
    private TextField subject;
    @FXML
    private TextField recipient;
    @FXML
    private Label recipient_error;
    @FXML
    private Label error_subject;
    @FXML
    private Button Send;
    @FXML
    private HTMLEditor messageEditor;

    private  SimpleStringProperty recipientProperty = new SimpleStringProperty();
    private  SimpleStringProperty subjectProperty = new SimpleStringProperty();

    FXMLLoader QuestionModalFXMLLoader;
    Stage QuestionModalStage;
    Scene QuestionModalScene = null;

    MainViewController MainViewControllerReference;


    /**
     * Sets the recipient's email address in the UI.
     * @param Recipient the recipient's email address.
     */
    public void setRecipient(String Recipient) {
        recipient.setText(Recipient);
    }

    /**
     * Sets the subject of the email in the UI.
     * @param Subject the subject of the email.
     */
    public void setSubject(String Subject) {
        subject.setText(Subject);
    }

    /**
     * Sets the HTML content of the email body.
     * @param messageContent the HTML content of the email body.
     */
    public void setMessageContent(String messageContent) {
        messageEditor.setHtmlText(messageContent);
    }


    /**
     * Initializes the controller with a reference to the main view controller.
     * Sets up bindings and prepares the modal loader.
     * @param MainViewControllerReference the main view controller.
     */
    public void initController(MainViewController MainViewControllerReference) {
        if(MainViewControllerReference != null){
            this.MainViewControllerReference = MainViewControllerReference;
        }

        QuestionModalFXMLLoader = new FXMLLoader(App.class.getResource("/view/QuestionModal.fxml"));

        try{
            QuestionModalScene = new Scene(QuestionModalFXMLLoader.load());
        }catch (IOException e){
            Logger.error("Cannot load QuestionModal.fxml", e);
        }

        recipientProperty.bind(recipient.textProperty());
        subjectProperty.bind(subject.textProperty());

        recipient_error.setVisible(false);
        error_subject.setVisible(false);

        Logger.info("New mail controller started");
    }


    /**
     * Handles the process of sending an email.
     * Validates the input fields and sends the email if valid.
     */
    @FXML
    public void handleSend() {

        recipient_error.setVisible(false);
        error_subject.setVisible(false);

        boolean error = false;
        ArrayList<String> recipients = new ArrayList<>();
        Collections.addAll(recipients, recipientProperty.get().split(","));

        for (String email : recipients) {
            email = email.trim();
            if (email.isEmpty() || !RegexUtils.validateEmail(email)) {
                recipient_error.setText("One or more email addresses are invalid");
                recipient_error.setVisible(true);
                error = true;
            }
        }

        if(subjectProperty.get().isEmpty()) {
            error_subject.setText("fill in the subject field");
            error_subject.setVisible(true);
            error = true;
        }

        String message = messageEditor.getHtmlText();
        if(message.contains("contenteditable=\"true\"")){
            message=message.replace("contenteditable=\"true\"", "contenteditable=\"false\"");
        }

        if(!error){
            MailSend mailSend = new MailSend(subjectProperty.get(), recipientProperty.get(),
                    message, recipient_error, error_subject);
            boolean res = mailSend.Send();  // Invia l'email
            if(!res){
                mail_error.setText(mailSend.getLastError());
            }else{
                InboxBroker.getSent().addMailFirst(mailSend.getSentMail());
                clearFields();
                serializeSentEmails();
                closeWindow();
                MainViewControllerReference.getNewMessageButton().setDisable(false);
            }

        }
    }

    /**
     * Cancels the current email draft and shows a confirmation modal.
     */
    public void Cancel(){

        QuestionModalStage = new Stage();
        QuestionModalStage.setTitle("Delete Mail");
        QuestionModalStage.setScene(QuestionModalScene);
        QuestionModalController QuestionModalController = QuestionModalFXMLLoader.getController();

        QuestionModalController.initController(this,"Do you really want to delete this message?");
        QuestionModalController.setDeleteModalStage(QuestionModalStage);
        QuestionModalStage.show();


    }

    /**
     * Callback method triggered when the user confirms an action in the modal.
     * @param options optional parameters passed during the callback.
     */
    @Override
    public void onCallback(Object options) {
        MainViewControllerReference.getNewMessageButton().setDisable(false);
        QuestionModalStage.close();
        clearFields();
        closeWindow();
    }

    /**
     * Serializes the list of sent emails to persistent storage.
     */
    private void serializeSentEmails() {
        InboxSerialDataAccess serializer = new InboxSerialDataAccess();
        serializer.serializeEmailList(new ArrayList<>(InboxBroker.getSent().getMailList()), InboxType.SENT, SessionControl.getCurrentUser().getEmail());
        Logger.info("Serialized emails sent");
    }

    /**
     * Clears the input fields in the email editor.
     */
    public void clearFields() {
        recipient.clear();
        subject.clear();
        messageEditor.setHtmlText("");
        Logger.info("Fields emptied successfully.");
    }

    /**
     * Closes the current email window.
     */
    private void closeWindow() {

        ((Stage) Send.getScene().getWindow()).close();
    }

}
