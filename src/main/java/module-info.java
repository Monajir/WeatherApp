module com.weatherapp.weatherapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;

    requires org.apache.httpcomponents.client5.httpclient5;
    requires org.apache.httpcomponents.core5.httpcore5;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;

    opens com.weatherapp.weatherapp to javafx.fxml;
    exports com.weatherapp.weatherapp;

    opens com.weatherapp.weatherapp.controller to javafx.fxml;
    opens com.weatherapp.weatherapp.model to com.fasterxml.jackson.databind;

    exports com.weatherapp.weatherapp.controller;
    exports com.weatherapp.weatherapp.model;
    exports com.weatherapp.weatherapp.service;

}