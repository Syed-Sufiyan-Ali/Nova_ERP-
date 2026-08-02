package app.database;

import app.exceptions.DatabaseException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * ConnectionManager
 *
 * Provides clean, consistent access to Hibernate {@link Session} objects.
 *
 * Patterns provided:
 *   - {@code inTransaction(Consumer)} — write operations (no return value)
 *   - {@code inTransactionWithResult(Function)} — write operations with return
 *   - {@code inSession(Function)} — read-only operations
 *
 * Responsibility: eliminate boilerplate session/transaction/rollback
 * code from every repository. Repositories call these helpers; they
 * never open sessions directly.
 */
public final class ConnectionManager {

    private static final Logger log = LoggerFactory.getLogger(ConnectionManager.class);

    private ConnectionManager() {}

    /**
     * Executes a write operation inside a transaction.
     * Rolls back and rethrows on any exception.
     *
     * @param action a consumer that receives an open Session
     * @throws DatabaseException on transaction failure
     */
    public static void inTransaction(Consumer<Session> action) {
        SessionFactory sf = HibernateConfig.getSessionFactory();
        Transaction tx = null;

        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            action.accept(session);
            tx.commit();
        } catch (Exception e) {
            rollback(tx);
            throw new DatabaseException("Transaction failed and was rolled back.", e);
        }
    }

    /**
     * Executes a write operation inside a transaction, returning a result.
     *
     * @param action a function that receives an open Session and returns T
     * @return the result of the function
     * @throws DatabaseException on transaction failure
     */
    public static <T> T inTransactionWithResult(Function<Session, T> action) {
        SessionFactory sf = HibernateConfig.getSessionFactory();
        Transaction tx = null;

        try (Session session = sf.openSession()) {
            tx = session.beginTransaction();
            T result = action.apply(session);
            tx.commit();
            return result;
        } catch (Exception e) {
            rollback(tx);
            throw new DatabaseException("Transaction failed and was rolled back.", e);
        }
    }

    /**
     * Executes a read-only operation without beginning a transaction.
     * Use for queries that do not modify data.
     *
     * @param action a function that receives an open Session and returns T
     * @return the result of the function
     * @throws DatabaseException on session failure
     */
    public static <T> T inSession(Function<Session, T> action) {
        SessionFactory sf = HibernateConfig.getSessionFactory();

        try (Session session = sf.openSession()) {
            session.setDefaultReadOnly(true);
            return action.apply(session);
        } catch (Exception e) {
            throw new DatabaseException("Read session failed.", e);
        }
    }

    // ── Private helpers ───────────────────────────────────────────────

    private static void rollback(Transaction tx) {
        if (tx != null && tx.isActive()) {
            try {
                tx.rollback();
                log.warn("Transaction rolled back.");
            } catch (Exception rollbackEx) {
                log.error("Rollback failed: {}", rollbackEx.getMessage(), rollbackEx);
            }
        }
    }
}
