module com.socialmedia {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.socialmedia to javafx.fxml;
    opens com.socialmedia.controller to javafx.fxml;
    opens com.socialmedia.model to javafx.base;

    exports com.socialmedia;
    exports com.socialmedia.controller;
    exports com.socialmedia.model;
}