module org.example.lostmc_launcher {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
//    requires org.postgresql.jdbc;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires jbcrypt;

    opens org.example.lostmc_launcher to javafx.fxml;
    exports org.example.lostmc_launcher;
}