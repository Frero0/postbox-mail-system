package controllers;

import app.App;
import dataAccess.InboxSerialDataAccess;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import model.*;
import org.tinylog.Logger;
import utils.Callback;
import utils.Colors;
import utils.InboxType;
import service.SessionControl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class MainViewController implements Callback {
    // @FXML annotation is used to inject element with fx:id in the controller with matching private attribute

    @FXML
    private ListView<String> RecipientList;
    @FXML
    private AnchorPane MainPane;
    @FXML
    private Pane MainMenu;
    @FXML
    private Button NewMessageButton;
    @FXML
    private Button SentButton;
    @FXML
    public Button LogoutButton;
    @FXML
    public Circle statusCircle;
    @FXML
    public Label userEmailLabel;
    @FXML
    private Button ReceivedButton;
    @FXML
    private Button QuitButton;
    @FXML
    private Pane statusBar;
    @FXML
    private Circle ConnectionStatusSemaphore;
    @FXML
    private Label ConnectionStatusLabel;
    @FXML
    private Label InboxTitleLabel;
    @FXML
    private Label InboxCountLabel;
    @FXML
    private Label EmptyStateLabel;
    @FXML
    private StackPane MailVisualizationStackPane;
    @FXML
    private ScrollPane MailListScrollPane;
    @FXML
    private VBox InboxVBox;
    @FXML
    private AnchorPane MailVisualizationPane;
    @FXML
    private Label FromLabel;
    @FXML
    private Label DateLabel;
    @FXML
    private Label SubjectLabel;
    @FXML
    private WebView MailVisualizationWebView;

    private Callback callback;

    Inbox received = InboxBroker.getReceived();

    Inbox sent = InboxBroker.getSent();
    private Stage AppReference;

    FXMLLoader newMailFXMLLoader;
    Scene MailScene;

    FXMLLoader QuestionModalFXMLLoader;
    Stage QuestionModalStage;
    Scene QuestionModalScene = null;
    MailProperty currentVisualizedMail = new MailProperty();
    private InboxType currentInboxTypeShowing;
    private Inbox currentInbox;

    SessionControl sessionControl;
    ScheduledExecutorService serverNotifier;

    // Passiamo il controller corrente

    /**
     * Initializes the controller with the callback and application stage.
     *
     * @param callback     The callback interface for navigation.
     * @param AppReference The main application stage.
     * @throws IOException If FXML files fail to load.
     */
    public void initController(Callback callback, Stage AppReference) throws IOException {
        this.AppReference = AppReference;
        this.callback = callback;

        AppReference.setOnCloseRequest(event -> {
            if (serverNotifier != null) {
                serverNotifier.shutdownNow();
            }
        });


        // Aggiorna il cerchio e l'email accanto
        if (SessionControl.getCurrentUser() != null) {
            String userEmail = SessionControl.getCurrentUser().getEmail();
            userEmailLabel.setText(userEmail);  // Imposta l'email dell'utente loggato
            statusCircle.setFill(Paint.valueOf("GREEN"));  // Imposta il colore verde per indicare stato attivo
            Logger.info("User logged in: " + userEmail);
        } else {
            userEmailLabel.setText("No user logged in");
            statusCircle.setFill(Paint.valueOf("RED"));  // Stato inattivo o non loggato
            Logger.warn("No user is logged in.");
        }

        ConnectionStatusLabel.textProperty().bind(Connection.getCurrentConnectionStatusStringProperty());

        ConnectionStatusLabel.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String oldStatus, String newStatus) {
                Logger.info("Connection status changed from {} to {}", oldStatus, newStatus);
                Platform.runLater(() -> {
                    switch (newStatus) {
                        case "Pending":
                            ConnectionStatusSemaphore.setFill(Paint.valueOf(Colors.Concrete)); // Stato PENDING

                            Logger.debug("Connection status set to PENDING. Color changed to Concrete.");
                            break;

                        case "Connected":
                            ConnectionStatusSemaphore.setFill(Paint.valueOf(Colors.Emerald)); // Stato CONNECTED

                            Logger.debug("Connection status set to CONNECTED. Color changed to Emerald.");
                            break;

                        case "Disconnected":
                            ConnectionStatusSemaphore.setFill(Paint.valueOf(Colors.Alizarin)); // Stato DISCONNECTED

                            Logger.debug("Connection status set to DISCONNECTED. Color changed to Alizarin.");
                            break;

                        default:
                            Logger.warn("Unknown connection status: {}", newStatus);
                    }
                });
            }
        });

        QuestionModalFXMLLoader = new FXMLLoader(App.class.getResource("/view/QuestionModal.fxml"));
        try {
            QuestionModalScene = new Scene(QuestionModalFXMLLoader.load());
        } catch (IOException e) {
            Logger.error("Cannot load QuestionModal.fxml", e);
        }

        SessionControl.loadSavedData();
        SessionControl.notifyOnline();
        loadInbox(InboxBroker.getReceived(), InboxType.RECEIVED);
        MailVisualizationWebView.getEngine().setJavaScriptEnabled(false);

        Runnable notifyServer = new Runnable() {
            public void run() {
                SessionControl.notifyOnline();
            }
        };

        serverNotifier = Executors.newSingleThreadScheduledExecutor();
        serverNotifier.scheduleAtFixedRate(notifyServer, 15, 15, TimeUnit.SECONDS); //5 seconds for demonstration purpose
    }

    /**
     * Draws the email inbox in the UI.
     *
     * @param inbox The inbox to draw.
     */
    private void drawInbox(Inbox inbox) {
        if (inbox != null && !inbox.getMailList().isEmpty()) {
            try {
                FXMLLoader MailLoader;

                for (int i = 0; i < inbox.getMailList().size(); i++) {
                    MailLoader = new FXMLLoader(App.class.getResource("/view/Mail.fxml"));
                    AnchorPane MailPane = MailLoader.load();
                    MailController mailController = MailLoader.getController();
                    mailController.initController(inbox.getMailList().get(i), this, inbox);
                    InboxVBox.getChildren().add(MailPane);
                }
            } catch (IOException e) {
                Logger.error("Cannot load Mail.fxml", e);
            }
        }
    }

    /**
     * Draws a single mail item in the UI.
     *
     * @param mail           The mail item to display.
     * @param inboxReference The inbox that contains the mail item.
     */
    private void drawSingleMail(Mail mail, Inbox inboxReference) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/view/Mail.fxml"));
            AnchorPane MailPane = fxmlLoader.load();
            MailController mailController = fxmlLoader.getController();
            mailController.initController(mail, this, inboxReference);
            InboxVBox.getChildren().addFirst(MailPane);


        } catch (IOException e) {
            Logger.error("Cannot load Mail.fxml", e);
        }
    }

    /**
     * Loads the specified inbox and displays its contents.
     *
     * @param current   The inbox to load.
     * @param inboxType The type of the inbox.
     */
    public void loadInbox(Inbox current, InboxType inboxType) {
        this.currentInboxTypeShowing = inboxType;
        this.currentInbox = current;
        InboxVBox.getChildren().clear();
        drawInbox(current);
        updateInboxHeader(current, inboxType);
        Logger.info(inboxType.toString() + " has been loaded and drawn");

        setMailListVisible();

        if (!current.isActionListenerCheck()) {
            current.getMailList().addListener(new ListChangeListener<Mail>() {
                @Override
                public void onChanged(Change<? extends Mail> change) {
                    while (change.next()) {

                        Logger.info("inbox changed");
                        //change.next();

                        if ((change.wasAdded() || change.wasRemoved()) && current == currentInbox) {
                            InboxVBox.getChildren().clear();
                            drawInbox(current);
                            updateInboxHeader(current, current.getType());
                        }
                    }
                }
            });
            current.setActionListenerCheck(true);
            Logger.info("Added action Listener on Inbox with type:" + currentInboxTypeShowing);
        }
    }

    /**
     * Loads the received emails inbox.
     *
     * @param actionEvent The triggering event.
     */
    public void LoadReceived(ActionEvent actionEvent) {
        loadInbox(InboxBroker.getReceived(), InboxType.RECEIVED);
    }

    /**
     * Loads the sent emails inbox.
     *
     * @param actionEvent The triggering event.
     */
    public void LoadSent(ActionEvent actionEvent) {
        loadInbox(InboxBroker.getSent(), InboxType.SENT);
    }

    /**
     * Quits the application after confirming with the user.
     */
    public void QuitApp() {
        Logger.info("QuitApp");
        try {
            if (QuestionModalStage == null) {
                QuestionModalStage = new Stage();
            }
            QuestionModalStage.setTitle("Quit App");
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/QuestionModal.fxml"));
            QuestionModalStage.setScene(new Scene(loader.load()));
            // Inizializza il controller del modal con il callback e il messaggio
            QuestionModalController controller = loader.getController();
            controller.initController(new Callback() {
                @Override
                public void onCallback(Object options) {
                    SessionControl.saveCurrentData();
                    // Chiudi l'app alla conferma
                    QuestionModalStage.close();
                    Platform.exit();
                    System.exit(0);
                }
            }, "Do you really want to quit?");
            controller.setDeleteModalStage(QuestionModalStage);  // Associa lo stage per poterlo chiudere
            QuestionModalStage.show();
        } catch (IOException e) {
            Logger.error("Cannot load QuestionModal.fxml", e);
        }
    }

    /**
     * Opens the mail visualization pane for the specified mail.
     *
     * @param mail The mail to visualize.
     */
    public void OpenMailVisualization(MailProperty mail) {
        Logger.info("Open mail visualization");
        //Logger.info(MailVisualizationStackPane.getChildren());
        currentVisualizedMail = mail;

        FromLabel.textProperty().unbind();
        DateLabel.textProperty().unbind();
        SubjectLabel.textProperty().unbind();
        FromLabel.textProperty().bind(currentVisualizedMail.fromProperty());
        RecipientList.setItems(currentVisualizedMail.getRecipient());
        DateLabel.textProperty().bind(currentVisualizedMail.dateProperty());
        SubjectLabel.textProperty().bind(currentVisualizedMail.subjectProperty());
        MailVisualizationWebView.getEngine().loadContent(currentVisualizedMail.getContent());

        setMailVisualizationVisible();
    }

    /**
     * Sets the mail visualization pane visible and hides the mail list pane.
     */
    private void setMailVisualizationVisible() {
        MailListScrollPane.setVisible(false);
        MailVisualizationPane.setVisible(true);
    }

    /**
     * Sets the mail list pane visible and hides the mail visualization pane.
     */
    private void setMailListVisible() {
        MailListScrollPane.setVisible(true);
        MailVisualizationPane.setVisible(false);
    }

    /**
     * Removes a mail from the specified inbox.
     *
     * @param mail           The mail to remove.
     * @param inboxReference The inbox from which the mail will be removed.
     */
    public void RemoveMail(Mail mail, Inbox inboxReference) {
        inboxReference.removeMail(mail);
        SessionControl.saveCurrentData();
    }

    /**
     * Opens a new window for composing a message.
     *
     * @param actionEvent The triggering event.
     */
    public void OpenNewMessageWindow(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/NewMail.fxml"));
            Stage newMailStage = new Stage();
            newMailStage.setTitle("Compose message");
            newMailStage.setScene(new Scene(loader.load()));
            loader.<NewMailController>getController().initController(this);
            newMailStage.setMinWidth(720);
            newMailStage.setMinHeight(560);
            newMailStage.setOnHidden(event -> NewMessageButton.setDisable(false));
            NewMessageButton.setDisable(true);
            newMailStage.show();
        } catch (IOException e) {
            Logger.error(e, "Unable to open composer");
        }
    }

    /**
     * Handles the callback action.
     *
     * @param options The options or data passed via the callback.
     */
    @Override
    public void onCallback(Object options) {
        QuestionModalStage.close();
        SessionControl.saveCurrentData();
        AppReference.close();
    }

    /**
     * Opens the mail list view.
     *
     * @param actionEvent The triggering event.
     */
    public void OpenMailList(ActionEvent actionEvent) {
        setMailListVisible();
    }

    /**
     * Logout the user and returns to the login screen.
     *
     * @param actionEvent The triggering event.
     */
    public void LogoutApp(ActionEvent actionEvent) {
        Logger.info("Logout app");
        try {
            if (QuestionModalStage == null) {  // Corretto il controllo per creare il modal solo se nullo
                QuestionModalStage = new Stage();
            }
            QuestionModalStage.setTitle("Logout Confirmation");
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/view/QuestionModal.fxml"));
            QuestionModalStage.setScene(new Scene(loader.load()));
            // Configura il controller del modal con il callback e il messaggio
            QuestionModalController controller = loader.getController();
            controller.initController(new Callback() {
                @Override
                public void onCallback(Object options) {
                    SessionControl.saveCurrentData(); // Salva i dati correnti
                    // Cancella la sessione utente
                    new SessionControl().clearSession();
                    // Chiudi il MainViewStage
                    Stage mainStage = (Stage) LogoutButton.getScene().getWindow();
                    if (mainStage != null) {
                        mainStage.close();
                    }
                    if (AppReference != null) {
                        AppReference.close();
                    }
                    // Chiudi il modal
                    QuestionModalStage.close();
                    serverNotifier.shutdownNow();
                    Platform.runLater(() -> {
                        Logger.info("Stato connessione impostato a DISCONNECTED.");
                        Connection.setCurrentConnectionStatus(Connection.ConnectionStatusType.DISCONNECTED);
                    });
                    // Ritorna alla schermata di login richiamando il callback principale
                    if (callback != null) {
                        callback.onCallback("logout");  // Riporta alla schermata di login
                    }
                    Logger.info("User has logged out and returned to LoginView.");
                }
            }, "Do you really want to logout?");
            controller.setDeleteModalStage(QuestionModalStage); // Associa lo stage per poterlo chiudere
            QuestionModalStage.show();
        } catch (IOException e) {
            Logger.error("Cannot load QuestionModal.fxml", e);
        }
    }

    /**
     * Gets the button for composing a new message.
     *
     * @return The new message button.
     */
    public Button getNewMessageButton() {
        return NewMessageButton;
    }

    private void updateInboxHeader(Inbox inbox, InboxType type) {
        String title = type == InboxType.RECEIVED ? "Inbox" : "Sent";
        int count = inbox.getMailList().size();
        InboxTitleLabel.setText(title);
        InboxCountLabel.setText(count + (count == 1 ? " message" : " messages"));
        EmptyStateLabel.setVisible(count == 0);
        EmptyStateLabel.setManaged(count == 0);
    }
}
