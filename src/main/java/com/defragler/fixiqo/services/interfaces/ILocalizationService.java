package com.defragler.fixiqo.services.interfaces;

import java.util.*;
import javafx.beans.property.*;

/**
 * JavaFX-aware localization service with runtime locale switching and binding support.
 *
 * <p>Key characteristics:
 * <ul>
 *     <li>Uses .properties-based ResourceBundle system</li>
 *     <li>Supports lazy loading of locale resources</li>
 *     <li>Provides JavaFX observable StringProperty bindings</li>
 *     <li>Ensures safe fallback resolution</li>
 * </ul>
 */
public interface ILocalizationService {

    StringProperty getStringProperty(String key);

    String get(String key);

    Set<Locale> getSupportedLocales();

    void setLocale(Locale locale);

    Locale getLocale();
}
