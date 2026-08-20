package app;

import controllers.LoginController;
import controllers.MainViewController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.tinylog.Logger;
import service.MailReceiver;
import service.SessionControl;
import utils.Callback;

import java.io.IOException;

import static utils.Constants.LoadFXMLFileGenericErrorMessage;

/**
 * Main application class for managing user sessions and switching between login and main views.
 * Handles initialization of the JavaFX application and manages the primary stages and scenes.
 */
public class App extends Application implements Callback {

    /**
     * FXMLLoader for the main view.
     */
    FXMLLoader mainViewFXMLLoader = new FXMLLoader(App.class.getResource("/view/MainView.fxml"));
    /**
     * FXMLLoader for the login view.
     */
    FXMLLoader loginFXMLLoader = new FXMLLoader(App.class.getResource("/view/Login.fxml"));
    /**
     * Scene for the main view.
     */
    Scene mainViewScene;
    /**
     * Scene for the login view.
     */
    Scene loginScene;
    /**
     * Primary stage for the main view.
     */
    Stage mainViewStage;
    /**
     * Primary stage for the login view.
     */
    Stage loginStage;
    /**
     * Thread for receiving mail notifications.
     */
    Thread mailReceiverThread;

    /**
     * Starts the JavaFX application and determines the initial view based on user session status.
     *
     * @param stage The primary stage of the application.
     * @throws IOException If there is an error loading FXML files.
     */
    @Override
    public void start(Stage stage) throws IOException {
        loginStage = stage;
        mainViewStage = new Stage();
        mailReceiverThread = new Thread(new MailReceiver());
        mailReceiverThread.setDaemon(true);
        mailReceiverThread.start();

        // Controllo se esiste una sessione utente attiva
        if (new SessionControl().checkForActiveSession()) {
            // Carica la sessione utente
            new SessionControl().loadSession();
            showMainView();  // Vai direttamente a MainView se c'è un utente attivo

        } else {
            // Mostra la schermata di login se non c'è un utente attivo
            showLoginView();

        }
    }

    /**
     * Displays the login view.
     *
     * @throws IOException If there is an error loading the login FXML file.
     */
    private void showLoginView() throws IOException {
        loginFXMLLoader = new FXMLLoader(App.class.getResource("/view/Login.fxml"));
        if (loginStage == null || !loginStage.isShowing()) {
            loginStage = new Stage(); //creo un nuovo stage dato che mainview è stato chiuso
        }

        // Inizializza il LoginController e imposta il callback per il login riuscito

        try {
            loginScene = new Scene(loginFXMLLoader.load());
        } catch (IOException e) {
            Logger.error(LoadFXMLFileGenericErrorMessage, e);
            throw e; // Rilancia l'eccezione per gestire eventuali errori di caricamento
        }

        loginStage.setTitle("Postbox — Sign in");
        loginStage.setScene(loginScene);
        loginStage.setResizable(true);


        // Inizializza il LoginController e imposta il callback per il login riuscito
        LoginController controller = loginFXMLLoader.getController();
        controller.initController(this);

        //mostra di nuovo schermata di login
        loginStage.show();
        Logger.info("Starting application with Login View");
    }

    /**
     * Displays the main view.
     *
     * @throws IOException If there is an error loading the main view FXML file.
     */
    private void showMainView() throws IOException {
        // Carica la MainView
        mainViewFXMLLoader = new FXMLLoader(App.class.getResource("/view/MainView.fxml"));
        try {
            mainViewScene = new Scene(mainViewFXMLLoader.load());
        } catch (IOException e) {
            Logger.error(LoadFXMLFileGenericErrorMessage, e);
            throw e; // Rilancia l'eccezione per gestire eventuali errori di caricamento
        }

        // Inizializza il MainViewController
        MainViewController controller = mainViewFXMLLoader.getController();
        controller.initController(this, mainViewStage);  // Passa lo stage al controller
        mainViewStage.setTitle("Postbox Mail");
        mainViewStage.setScene(mainViewScene);
        mainViewStage.setMinWidth(980);
        mainViewStage.setMinHeight(640);
        mainViewStage.show();


        // Chiude la schermata di login se attiva
        if (loginStage.isShowing()) {
            loginStage.hide();
        }


    }

    /**
     * Callback method invoked by controllers for actions such as login and logout.
     *
     * @param options Action options from the controller.
     */
    @Override
    public void onCallback(Object options) {
        // Callback dal LoginController dopo il login riuscito
        try {
            if ("logout".equals(options)) {
                Logger.info("Redo login");
                showLoginView();
            } else if ("loginSuccess".equals(options)) showMainView();
        } catch (IOException e) {
            Logger.error("Error transitioning View", e);
        }
    }

    /**
     * Main method to launch the application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch();
    }

    @Override
    public void stop() {
        if (SessionControl.hasCurrentUser()) {
            SessionControl.saveCurrentData();
        }
    }
}
