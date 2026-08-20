package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import service.SessionControl;
import model.UserProperty;
import org.tinylog.Logger;
import utils.Callback;

import java.util.regex.Pattern;

public class LoginController {

    /**
     * Main pane for the login view.
     */
    @FXML
    public AnchorPane LoginMainPane;
    /**
     * Text field for entering the username (email).
     */
    @FXML
    private TextField UsernameField;
    /**
     * Password field for entering the user's password.
     */
    /**
     * Label for displaying login messages.
     */
    @FXML
    private Label MessageLabel;
    /**
     * Button to trigger the login action.
     */
    @FXML
    private Button LoginButton;
    /**
     * Button to exit the application.
     */
    @FXML
    private Button ExitButton;
    /**
     * Label for indicating invalid username input.
     */
    @FXML
    private Label notvalidusername;
    /**
     * Pattern for validating email input.
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    /**
     * Pattern for validating password input (currently unused).
     */
    /**
     * Property for binding the username (email) input.
     */
    private SimpleStringProperty email = new SimpleStringProperty();
    //private SimpleStringProperty password = new SimpleStringProperty();
    /**
     * Callback interface for communicating with the main application.
     */
    private Callback callback;

    /**
     * Initializes the controller and sets up bindings and initial state.
     *
     * @param callback The callback interface for application navigation.
     */
    public void initController(Callback callback) {
        UsernameField.clear();
        //PasswordField.clear();
        MessageLabel.setText("");
        MessageLabel.setVisible(false);
        email.bind(UsernameField.textProperty());
        //password.bind(PasswordField.textProperty());
        this.callback = callback;
        Logger.info("LoginController initialized");
    }

    /**
     * Handles the login action triggered by the user.
     */
    @FXML
    public void handleLoginAction() {
        try {
            if (validateInput()) {
                UserProperty loggedUser = new UserProperty(email.getValue(), /*password.getValue(),*/ email.getValue());
                SessionControl.setCurrentUser(loggedUser);

                SessionControl.notifyServerLogin();
                navigateToHomeScreen();
            } else {
                MessageLabel.setText("Login failed. Please check your username and password.");

                MessageLabel.setVisible(true);
            }
        } catch (IllegalStateException e) {
            SessionControl.setCurrentUser(null);
            MessageLabel.setText(e.getMessage());
            MessageLabel.setVisible(true);
            Logger.error("Login failed: {}", e.getMessage());
        }
    }

    /**
     * Handles the action to exit the application.
     */
    @FXML
    public void handleExitAction() {
        SessionControl.notifyServerLogout();
        Stage stage = (Stage) ExitButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Validates the email and password input.
     *
     * @return true if the input is valid, false otherwise.
     */
    private boolean validateInput() {
        if (email.getValue() == null || !EMAIL_PATTERN.matcher(email.getValue().trim()).matches()) {
            MessageLabel.setText("Invalid email format.");
            MessageLabel.setVisible(true);
            return false;
        }

//        if (!PASSWORD_PATTERN.matcher(password.getValue()).matches()) {
//            MessageLabel.setText("Password must be at least 8 characters, including one uppercase letter, one lowercase letter, and one number.");
//            MessageLabel.setVisible(true);
//            return false;
//        }

        // Se entrambi sono validi

        MessageLabel.setText("");
        MessageLabel.setVisible(false);
        return true;
    }

    /**
     * Navigates to the main application screen upon successful login.
     */
    private void navigateToHomeScreen() {
        callback.onCallback("loginSuccess");  // Chiama il callback per passare a MainView
    }

    /**
     * Resets the input fields and messages.
     */
    @FXML
    public void handleResetAction() {
        UsernameField.clear();
        MessageLabel.setText("");
        MessageLabel.setVisible(false);
    }
}
