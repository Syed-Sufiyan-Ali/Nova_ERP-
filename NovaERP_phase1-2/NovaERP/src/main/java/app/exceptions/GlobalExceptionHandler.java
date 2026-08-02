package app.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * GlobalExceptionHandler
 *
 * Installs handlers for:
 *   1. Uncaught exceptions on the JavaFX Application Thread
 *   2. Uncaught exceptions on any other thread
 *
 * Responsibility: ensure no exception silently swallows the stack trace,
 * and provide a single place to hook in future crash-reporting logic.
 *
 * Install once during AppBootstrap initialization.
 */
public final class GlobalExceptionHandler
        implements Thread.UncaughtExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final GlobalExceptionHandler INSTANCE =
            new GlobalExceptionHandler();

    private GlobalExceptionHandler() {}

    public static GlobalExceptionHandler getInstance() {
        return INSTANCE;
    }

    /**
     * Installs this handler as the default for all threads.
     * Must be called before any background work starts.
     */
    public void install() {
        Thread.setDefaultUncaughtExceptionHandler(this);
        log.info("GlobalExceptionHandler installed.");
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        if (throwable instanceof AppException appEx) {
            log.error("Unhandled application exception on thread '{}': [{}] {}",
                    thread.getName(), appEx.getErrorCode(), appEx.getMessage(), appEx);
        } else {
            log.error("Unhandled exception on thread '{}': {}",
                    thread.getName(), throwable.getMessage(), throwable);
        }

        // Future: hook crash reporter / user-facing error dialog here
    }
}
