package app.utils;

import app.exceptions.AppException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/**
 * ResourceLoader
 *
 * Centralizes all classpath resource loading for the UI layer.
 * No controller or scene class should call {@code getClass().getResource()} directly.
 *
 * Responsibility: resolve resource paths, fail fast with clear error messages,
 * and prevent missing-resource bugs from surfacing as NullPointerExceptions.
 */
public final class ResourceLoader {

    private static final Logger log = LoggerFactory.getLogger(ResourceLoader.class);

    private ResourceLoader() {}

    // ── FXML ──────────────────────────────────────────────────────────

    /**
     * Loads an FXML file and returns its root node.
     * The FXML loader is created fresh for each load so controllers
     * are instantiated cleanly every time.
     *
     * @param fxmlPath classpath path, e.g. "/fxml/Dashboard.fxml"
     * @return the root Parent node
     * @throws AppException if the file is not found or cannot be parsed
     */
    public static Parent loadFxml(String fxmlPath) {
        URL url = resolveUrl(fxmlPath);
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            log.debug("FXML loaded: {}", fxmlPath);
            return root;
        } catch (IOException e) {
            throw new AppException("FXML_LOAD_ERROR",
                    "Failed to load FXML: " + fxmlPath, e);
        }
    }

    /**
     * Creates an FXMLLoader for a given path WITHOUT loading it.
     * Use when you need access to the controller after loading.
     *
     * @param fxmlPath classpath path
     * @return configured FXMLLoader, not yet loaded
     */
    public static FXMLLoader createLoader(String fxmlPath) {
        URL url = resolveUrl(fxmlPath);
        return new FXMLLoader(url);
    }

    // ── CSS ───────────────────────────────────────────────────────────

    /**
     * Resolves a CSS file as an external form URL string suitable
     * for {@code scene.getStylesheets().add(...)}.
     *
     * @param cssPath classpath path, e.g. "/css/theme.css"
     * @return the external URL string
     * @throws AppException if the CSS file is not found
     */
    public static String loadCss(String cssPath) {
        URL url = resolveUrl(cssPath);
        String externalForm = url.toExternalForm();
        log.debug("CSS resolved: {}", cssPath);
        return externalForm;
    }

    // ── Images ────────────────────────────────────────────────────────

    /**
     * Loads an image from the classpath.
     *
     * @param imagePath classpath path, e.g. "/icons/logo.png"
     * @return JavaFX Image
     * @throws AppException if the image is not found or cannot be loaded
     */
    public static Image loadImage(String imagePath) {
        try (InputStream is = openStream(imagePath)) {
            Image image = new Image(is);
            log.debug("Image loaded: {}", imagePath);
            return image;
        } catch (IOException e) {
            throw new AppException("IMAGE_LOAD_ERROR",
                    "Failed to load image: " + imagePath, e);
        }
    }

    // ── Generic ───────────────────────────────────────────────────────

    /**
     * Opens an InputStream for any classpath resource.
     * Caller is responsible for closing it.
     *
     * @param path classpath path
     * @return InputStream; never null
     * @throws AppException if the resource is not found
     */
    public static InputStream openStream(String path) {
        InputStream is = ResourceLoader.class.getResourceAsStream(path);
        if (is == null) {
            throw new AppException("RESOURCE_NOT_FOUND",
                    "Resource not found on classpath: " + path);
        }
        return is;
    }

    // ── Private helpers ───────────────────────────────────────────────

    private static URL resolveUrl(String path) {
        URL url = ResourceLoader.class.getResource(path);
        if (url == null) {
            throw new AppException("RESOURCE_NOT_FOUND",
                    "Resource not found on classpath: " + path);
        }
        return url;
    }
}
