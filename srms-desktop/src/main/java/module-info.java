module com.example.srms {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires org.json;
    requires itextpdf;
    requires java.management;

    opens com.example.srms.controllers to javafx.fxml;
    opens com.example.srms.models to javafx.base;
    exports com.example.srms;
}