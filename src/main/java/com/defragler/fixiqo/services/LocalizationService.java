package com.defragler.fixiqo.services;

import com.defragler.fixiqo.exceptions.*;
import com.defragler.fixiqo.exceptions.enums.*;
import com.defragler.fixiqo.services.interfaces.*;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.nio.charset.*;
import javafx.application.*;
import javafx.beans.property.*;


/**
 * Properties-based localization service with:
 * <ul>
 *     <li>Lazy-loaded ResourceBundle caching</li>
 *     <li>JavaFX reactive bindings</li>
 *     <li>Runtime locale switching</li>
 *     <li>Hot-reload support via cache invalidation</li>
 * </ul>
 */
public class LocalizationService implements ILocalizationService {

    private static final Locale FALLBACK_LOCALE = Locale.ENGLISH;

    private final Map<Locale, String> resourceMap;
    private final Map<Locale, Properties> bundles = new ConcurrentHashMap<>();
    private final Map<String, StringProperty> bindings = new ConcurrentHashMap<>();

    private final Set<Locale> supportedLocales;

    private volatile Locale currentLocale;

    public LocalizationService(Locale defaultLocale, Map<Locale, String> resourceMap) {
        this.resourceMap = Map.copyOf(resourceMap);
        this.supportedLocales = Collections.unmodifiableSet(resourceMap.keySet());

        if (!supportedLocales.contains(defaultLocale))
            throw new ServiceException(ExceptionLevel.ERROR, "Default locale is not supported: " + defaultLocale);

        this.currentLocale = defaultLocale;
        getBundle(defaultLocale);
    }

    // =========================================================
    // CORE
    // =========================================================

    @Override
    public String get(String key) {
        Objects.requireNonNull(key);
        String value = getInternal(currentLocale, key);

        if (value != null)
            return value;

        value = getInternal(FALLBACK_LOCALE, key);
        return value != null ? value : key;
    }

    private String getInternal(Locale locale, String key) {
        Properties properties = getBundle(locale);
        return properties.getProperty(key);
    }

    // =========================================================
    // BINDINGS
    // =========================================================

    @Override
    public StringProperty getStringProperty(String key) {
        return bindings.computeIfAbsent(key, k -> new SimpleStringProperty(get(k)));
    }

    private void refreshBindings() {
        Runnable action = () ->
              bindings.forEach((key, property) -> property.set(get(key)));

        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    // =========================================================
    // LOCALE
    // =========================================================

    @Override
    public synchronized void setLocale(Locale locale) {
        if (!supportedLocales.contains(locale))
            throw new ServiceException(ExceptionLevel.ERROR, "Unsupported locale: " + locale);

        if (Objects.equals(currentLocale, locale))
            return;

        currentLocale = locale;
        getBundle(locale);
        refreshBindings();
    }

    @Override
    public Locale getLocale() {
        return currentLocale;
    }

    @Override
    public Set<Locale> getSupportedLocales() {
        return supportedLocales;
    }

    // =========================================================
    // HOT RELOAD
    // =========================================================

    public synchronized void reload(Locale locale) {
        bundles.remove(locale);
        getBundle(locale);
        refreshBindings();
    }

    public synchronized void reloadAll() {
        bundles.clear();
        getBundle(currentLocale);
        refreshBindings();
    }

    // =========================================================
    // INTERNAL
    // =========================================================

    private Properties getBundle(Locale locale) {
        return bundles.computeIfAbsent(locale, this::loadBundle);
    }

    private Properties loadBundle(Locale locale) {
        String resourcePath = resourceMap.get(locale);

        if (resourcePath == null)
            throw new ServiceException(ExceptionLevel.ERROR, "Missing resource path for locale: " + locale);

        try (InputStream stream = getClass().getResourceAsStream(resourcePath)) {
            if (stream == null)
                throw new ServiceException(ExceptionLevel.ERROR, "Localization file not found: " + resourcePath);

            Properties properties = new Properties();
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            return properties;
        } catch (IOException e) {
            throw new ServiceException(ExceptionLevel.ERROR, "Failed to load localization: " + resourcePath, e);
        }
    }
}
