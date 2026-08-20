package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Mail;
import org.tinylog.Logger;
import service.MailReceiver;
import service.StartupService;
import service.UncheckedQueue;
import service.WorkloadManager;

import java.io.IOException;

public class App extends Application {
    public StartupService startupService;
    @Override
    public void start(Stage stage) throws IOException {

        startupService = new StartupService();

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/view/MainView.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Postbox Server");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.show();

        stage.setOnCloseRequest(event -> {
            Logger.info("App requested Workload Service Shutdown");
            startupService.getWorkloadManager().shutdown();
        });

    }

    public static void main(String[] args) {
        launch();
    }
}
