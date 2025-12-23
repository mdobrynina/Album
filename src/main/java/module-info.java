module com.example.album {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires com.google.gson;

    opens com.example.album to javafx.fxml;
    exports com.example.album;
    opens com.example.album.model to com.google.gson;
    opens com.example.album.collection to com.google.gson;
}
