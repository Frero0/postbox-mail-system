package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.tinylog.Logger;
import utils.Callback;


/**
 * Controller for the confirmation modal used to prompt user actions.
 * Provides methods to set up the modal, handle user interaction, and communicate back to the parent controller.
 */
public class QuestionModalController {

    @FXML
    private Button acceptance;
    @FXML
    private Button denial;
    @FXML
    private Label MessageLabel;

    private Stage DeleteModalStage;

    private Stage ParentStage;

    private Callback callback;

    /**
     * Initializes the modal with a callback and message to display.
     *
     * @param callback the callback to execute when an action is confirmed.
     * @param message the message to display in the modal.
     * @throws IllegalArgumentException if the callback is null.
     */
    public void initController(Callback callback, String message) {
        if (callback == null) {Logger.error("Callback is null!"); throw new IllegalArgumentException("Callback is null");}
        this.callback = callback;
        MessageLabel.setText(message);
    }

    /**
     * Sets the stage for the delete modal.
     *
     * @param deleteModalStage the stage to set as the delete modal.
     */
    public void setDeleteModalStage(Stage deleteModalStage) {
        this.DeleteModalStage = deleteModalStage;
    }

    public void setParentStage(Stage parentStage) {
        this.ParentStage = parentStage;
    }

    /**
     * Closes the modal and invokes the callback with no parameters.
     */
    @FXML
    public void close(){
        callback.onCallback(null);
    }

    @FXML
    public void maintenance(){
        if (DeleteModalStage != null) {
            Logger.info("Closing the delete modal stage.");
            DeleteModalStage.close();
        } else {
            Logger.warn("DeleteModalStage is null, cannot close the modal.");
        }
    }

    /**
     * Confirms the action and triggers the callback.
     * Logs a debug message and checks for the presence of the callback.
     */
    public void confirmAction(){
        Logger.debug("ConfirmAction");
        if(callback != null){
            callback.onCallback(null);
        } else {
            Logger.error("Callback is null!");
        }
    }

    /**
     * Cancels the action and closes the delete modal stage.
     * Logs a debug message before closing.
     */
    public void cancelAction(){
        Logger.debug("CancelAction");
        if (DeleteModalStage != null) {
            DeleteModalStage.close();
        }
    }


}