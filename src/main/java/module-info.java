module cl.duoc.autolimpio {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.autolimpio to javafx.fxml;
    opens model to javafx.base;

    exports cl.duoc.autolimpio;
}
