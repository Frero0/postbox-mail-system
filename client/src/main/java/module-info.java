module it.unito.postbox.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.tinylog.api;
    requires com.google.gson;

    opens app to javafx.fxml;
    exports app;
    exports controllers;
    opens controllers to javafx.fxml;

    opens model to com.google.gson;
    opens service to com.google.gson;
}
