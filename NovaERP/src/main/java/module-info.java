/**
 * NovaERP — Manufacturing ERP Desktop Application
 *
 * Module descriptor for Java Platform Module System (JPMS).
 * All JavaFX packages must be opened reflectively so FXMLLoader
 * can instantiate controllers at runtime.
 */
module app.novaerp {

    // ── JavaFX ────────────────────────────────────────────────────────
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;

    // ── Hibernate / JPA ───────────────────────────────────────────────
    requires org.hibernate.orm.core;
    requires jakarta.persistence;

    // ── HikariCP ──────────────────────────────────────────────────────
    requires com.zaxxer.hikari;

    // ── MySQL ─────────────────────────────────────────────────────────
    requires mysql.connector.j;

    // ── Logging ───────────────────────────────────────────────────────
    requires org.slf4j;
    requires ch.qos.logback.classic;
    requires ch.qos.logback.core;

    // ── Java SE modules needed by Hibernate ───────────────────────────
    requires java.sql;
    requires java.naming;
    requires java.xml;
    requires java.prefs;

    // ── Open controller packages to JavaFX (FXML reflection) ─────────
    // Every package that contains an @FXML-annotated controller
    // must be opened to javafx.fxml
    opens app.controllers to javafx.fxml;
    opens app.views to javafx.fxml;
    opens app.navigation to javafx.fxml;

    // ── Open model package to Hibernate (proxy generation) ───────────
    opens app.models to org.hibernate.orm.core;

    // ── Exported packages (accessible by other modules) ───────────────
    exports app.views;
    exports app.config;
    exports app.constants;
    exports app.database;
    exports app.models;
    exports app.repositories;
    exports app.services;
    exports app.controllers;
    exports app.navigation;
    exports app.components;
    exports app.dto;
    exports app.exceptions;
    exports app.validation;
    exports app.security;
    exports app.utils;
}
