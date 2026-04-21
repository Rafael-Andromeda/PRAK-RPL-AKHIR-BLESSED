module com.nasigoreng71.pos {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.nasigoreng71.pos to javafx.fxml;
    opens com.nasigoreng71.pos.controller to javafx.fxml;
    opens com.nasigoreng71.pos.model to javafx.base;

    exports com.nasigoreng71.pos;
}
