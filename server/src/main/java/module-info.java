module it.unito.postbox.server {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.tinylog.api;
    requires com.google.gson;


    opens app to javafx.fxml;
    exports app;
    exports controllers;
    exports model;
    exports service;
    exports utils;
    opens controllers to javafx.fxml;
    opens model to com.google.gson;
}
