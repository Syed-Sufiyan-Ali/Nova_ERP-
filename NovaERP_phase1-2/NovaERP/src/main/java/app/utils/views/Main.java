package app.views;

/**
 * Main
 *
 * Plain Java entry point — does not extend {@link javafx.application.Application}.
 *
 * This indirection is required for two reasons:
 *   1. jpackage and some launchers fail when the main class extends Application
 *      and JavaFX is on the module path rather than the classpath.
 *   2. It gives us a clean place to add pre-JavaFX initialization
 *      (e.g. system property configuration) without touching NovaERP.java.
 *
 * All real startup logic lives in {@link NovaERP} → {@link AppBootstrap}.
 */
public class Main {

    public static void main(String[] args) {
        // Configure system properties before JavaFX starts
        System.setProperty("prism.lcdtext", "false"); // Better text rendering on HiDPI
        System.setProperty("prism.text", "t2k");

        // Launch JavaFX
        NovaERP.launch(NovaERP.class, args);
    }
}
