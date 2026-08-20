package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import model.Console;
import model.Session;

/**
 * Controller for the main view of the application.
 * The MainViewController manages the user interface components of the main application view,
 * linking them to the session data and providing real-time updates of logged-in users,
 * available email addresses, and system console output.
 */
public class MainViewController {

    /**
     * The main anchor pane of the view, serving as the root container for all UI components.
     */
    public AnchorPane MainViewAnchorPane;

    /**
     * The tab pane container for organizing different sections of the main application view.
     */
    public TabPane MainViewTabPane;

    /**
     * List view displaying the currently logged-in users.
     */
    @FXML
    public ListView<String> LoggedUserListView;

    /**
     * List view displaying the available email addresses.
     */
    @FXML
    public ListView<String> AvailableMailListView;

    /**
     * The text area displaying the console output, bound to the application's Console instance.
     */
    private final Session session = Session.getInstance();

    /**
     * The session model instance used to retrieve data for logged users and available email addresses.
     */
    public TextArea ConsoleTextArea;

    /**
     * Initializes the MainViewController components and binds UI elements to the corresponding session data.
     * This method is automatically invoked by the JavaFX framework during the controller initialization process.
     * It performs the following tasks:
     * Links the list view of logged users to an observable list from the session model.
     * Links the list view of available email addresses to an observable list from the session model.
     * Binds the console text area to display output from the shared console instance.
     * Ensures the console text area is read-only to prevent user input.
     *
     * @see Console#getOutputStringProperty()
     */
    public void initialize() {
        //linking data with graphic list
        LoggedUserListView.setItems(session.getLoggedUsersObservable());
        AvailableMailListView.setItems(session.getAvailableMailObservable());
        ConsoleTextArea.setEditable(false);
        ConsoleTextArea.textProperty().bind(Console.getInstance().getOutputStringProperty());
    }
}
