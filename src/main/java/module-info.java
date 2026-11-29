module com.mybakemanager.bakemanager {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;

    opens com.mybakemanager.bakemanager to javafx.fxml;
    exports com.mybakemanager.bakemanager;
}