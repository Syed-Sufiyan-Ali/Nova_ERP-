package app.config;

import app.constants.AppConstants;
import app.exceptions.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigLoader
 *
 * Loads application configuration from the classpath.
 *
 * Loading order (later values override earlier ones):
 *   1. /config/app.properties       — base config, always present
 *   2. /config/app-{env}.properties — environment override, optional
 *
 * The active environment is resolved from the system property
 * {@code app.env}, falling back to the {@code APP_ENV} environment
 * variable, then defaulting to "development".
 *
 * Responsibility: pure configuration loading — no business logic.
 */
public final class ConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(ConfigLoader.class);

    private static final String BASE_CONFIG_PATH = "/config/app.properties";
    private static final String ENV_CONFIG_TEMPLATE = "/config/app-%s.properties";
    private static final String SYSTEM_PROP_ENV = "app.env";
    private static final String ENV_VAR_ENV = "APP_ENV";

    private ConfigLoader() {}

    /**
     * Loads and merges configuration properties.
     *
     * @return merged Properties; never null
     * @throws ConfigurationException if the base config file cannot be loaded
     */
    public static Properties load() {
        Properties props = new Properties();

        loadBase(props);
        loadEnvironmentOverride(props);

        log.info("Configuration loaded. Environment: {}",
                props.getProperty(AppConstants.CFG_APP_ENV, AppConstants.ENV_DEVELOPMENT));

        return props;
    }

    // ── Private helpers ───────────────────────────────────────────────

    private static void loadBase(Properties props) {
        try (InputStream in = ConfigLoader.class.getResourceAsStream(BASE_CONFIG_PATH)) {
            if (in == null) {
                throw new ConfigurationException(
                        "Base configuration file not found on classpath: " + BASE_CONFIG_PATH);
            }
            props.load(in);
            log.debug("Loaded base config: {}", BASE_CONFIG_PATH);
        } catch (IOException e) {
            throw new ConfigurationException(
                    "Failed to read base configuration file: " + BASE_CONFIG_PATH, e);
        }
    }

    private static void loadEnvironmentOverride(Properties props) {
        String env = resolveEnvironment();
        props.setProperty(AppConstants.CFG_APP_ENV, env);

        String envConfigPath = String.format(ENV_CONFIG_TEMPLATE, env);
        try (InputStream in = ConfigLoader.class.getResourceAsStream(envConfigPath)) {
            if (in == null) {
                log.debug("No environment override file found for env '{}' — using base config only.", env);
                return;
            }
            props.load(in);
            log.info("Loaded environment override config: {}", envConfigPath);
        } catch (IOException e) {
            // Environment override is optional; log a warning and continue
            log.warn("Could not read environment config '{}': {}", envConfigPath, e.getMessage());
        }
    }

    private static String resolveEnvironment() {
        // 1. JVM system property (-Dapp.env=production)
        String env = System.getProperty(SYSTEM_PROP_ENV);
        if (env != null && !env.isBlank()) {
            return env.trim().toLowerCase();
        }
        // 2. OS environment variable (APP_ENV=production)
        env = System.getenv(ENV_VAR_ENV);
        if (env != null && !env.isBlank()) {
            return env.trim().toLowerCase();
        }
        // 3. Default
        return AppConstants.ENV_DEVELOPMENT;
    }
}
