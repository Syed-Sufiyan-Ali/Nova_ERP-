package app.database;

import app.config.AppConfig;
import app.exceptions.DatabaseException;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * HibernateConfig
 *
 * Builds and manages the Hibernate {@link SessionFactory}.
 * Uses the HikariCP {@link DataSource} from {@link DatabaseConfig}
 * rather than letting Hibernate manage its own connection pool.
 *
 * Responsibility: Hibernate bootstrap only.
 * Entity scanning is performed by annotating entities with @Entity
 * and registering them here as more modules are added.
 */
public final class HibernateConfig {

    private static final Logger log = LoggerFactory.getLogger(HibernateConfig.class);

    private static volatile SessionFactory sessionFactory;

    private HibernateConfig() {}

    /**
     * Builds the SessionFactory.
     * Must be called after {@link DatabaseConfig#initialize()}.
     *
     * @throws DatabaseException if the factory cannot be built
     */
    public static void initialize() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            log.warn("HibernateConfig already initialized — skipping.");
            return;
        }

        try {
            DataSource ds = DatabaseConfig.getDataSource();
            AppConfig cfg = AppConfig.getInstance();

            Configuration hibernateCfg = new Configuration();
            hibernateCfg.setProperties(buildHibernateProperties(cfg));

            // Provide our HikariCP DataSource to Hibernate
            hibernateCfg.setProperty(AvailableSettings.JAKARTA_JTA_DATASOURCE, "");
            hibernateCfg.getProperties().put(AvailableSettings.JAKARTA_NON_JTA_DATASOURCE, ds);

            // ── Register entity classes here as modules are added ─────
            // hibernateCfg.addAnnotatedClass(app.models.SomeEntity.class);
            // ─────────────────────────────────────────────────────────

            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                    .applySettings(hibernateCfg.getProperties())
                    .build();

            sessionFactory = hibernateCfg.buildSessionFactory(serviceRegistry);

            log.info("Hibernate SessionFactory initialized. dialect={}",
                    cfg.isDevelopment() ? "MySQL8Dialect [dev]" : "MySQL8Dialect [prod]");

        } catch (Exception e) {
            throw new DatabaseException(
                    "Failed to build Hibernate SessionFactory: " + e.getMessage(), e);
        }
    }

    /**
     * Returns the active SessionFactory.
     *
     * @throws IllegalStateException if not yet initialized
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            throw new IllegalStateException(
                    "HibernateConfig not initialized. Call HibernateConfig.initialize() first.");
        }
        return sessionFactory;
    }

    /**
     * Closes the SessionFactory.
     * Called by the shutdown hook in AppBootstrap.
     */
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            log.info("Hibernate SessionFactory closed.");
        }
    }

    // ── Private helpers ───────────────────────────────────────────────

    private static Properties buildHibernateProperties(AppConfig cfg) {
        Properties props = new Properties();

        // Dialect
        props.setProperty(AvailableSettings.DIALECT,
                "org.hibernate.dialect.MySQLDialect");

        // DDL — "validate" on production, "update" on development
        // For Milestone 1.1 (no ERP tables yet): "none"
        props.setProperty(AvailableSettings.HBM2DDL_AUTO, "none");

        // SQL Logging (only in development)
        String showSql = cfg.isDevelopment() ? "true" : "false";
        props.setProperty(AvailableSettings.SHOW_SQL, showSql);
        props.setProperty(AvailableSettings.FORMAT_SQL, showSql);

        // Connection handling
        props.setProperty(AvailableSettings.CONNECTION_PROVIDER_DISABLES_AUTOCOMMIT, "true");

        // Statistics (useful during development)
        props.setProperty(AvailableSettings.GENERATE_STATISTICS,
                cfg.isDevelopment() ? "true" : "false");

        return props;
    }
}
