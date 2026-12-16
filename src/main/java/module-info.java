module EarthSound {
    requires com.h2database;
    requires com.jfoenix;
    requires com.sun.xml.bind;
    requires jakarta.xml.bind;
    requires java.desktop;
    requires java.youtube.downloader;
    requires java.sql;
    requires jave.core;
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;
    requires org.slf4j;

    opens com.EarthSound.controllers to com.jfoenix, javafx.base, javafx.controls, javafx.fxml, javafx.graphics, javafx.media;
    opens com.EarthSound.models.beans to jakarta.xml.bind;
    opens com.EarthSound.utils to com.sun.xml.bind, com.sun.xml.bind.core, jakarta.xml.bind;
    exports com.EarthSound;
}