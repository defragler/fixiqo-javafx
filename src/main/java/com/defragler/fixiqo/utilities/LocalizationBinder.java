package com.defragler.fixiqo.utilities;

import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.exceptions.*;
import com.defragler.fixiqo.exceptions.enums.*;
import com.defragler.fixiqo.services.interfaces.*;

import java.lang.reflect.*;

import javafx.scene.control.*;
import javafx.scene.text.*;

/**
 * Reflection-based utility for automatic JavaFX localization binding.
 *
 * <p>This binder scans controller fields annotated with {@link Localized}
 * and binds UI properties to {@link ILocalizationService} values.
 *
 * <p>Supported controls:
 * <ul>
 *     <li>Labeled → textProperty()</li>
 *     <li>TextInputControl → promptTextProperty()</li>
 *     <li>Text → textProperty()</li>
 *     <li>TableColumn → textProperty()</li>
 *     <li>TreeTableColumn → textProperty()</li>
 *     <li>ComboBoxBase → promptTextProperty()</li>
 *     <li>ChoiceBox → accessibleTextProperty()</li>
 *     <li>MenuItem → textProperty()</li>
 *     <li>Tab → textProperty()</li>
 *     <li>Tooltip → textProperty()</li>
 * </ul>
 */
public final class LocalizationBinder {

    private final ILocalizationService localizationService;

    /**
     * Creates a new LocalizationBinder instance.
     *
     * @param localizationService localization service
     */
    public LocalizationBinder(ILocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    /**
     * Automatically binds all fields annotated with @Localized
     * inside the specified controller.
     *
     * @param controller controller instance
     */
    public void bind(Object controller) {
        for (Field field : controller.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(Localized.class)) continue;

            field.setAccessible(true);

            Localized annotation = field.getAnnotation(Localized.class);
            String key = annotation.value();
            try {
                Object node = field.get(controller);

                if (node == null) {
                    continue;
                }

                var property = localizationService.getStringProperty(key);

                /*
                 * Standard labeled controls:
                 * Label, Button, CheckBox, RadioButton, Hyperlink, etc.
                 */
                if (node instanceof Labeled labeled) {
                    labeled.textProperty().bind(property);
                }

                /*
                 * TextField, PasswordField, TextArea, etc.
                 */
                else if (node instanceof TextInputControl input) {
                    input.promptTextProperty().bind(property);
                }

                /*
                 * javafx.scene.text.Text
                 */
                else if (node instanceof Text text) {
                    text.textProperty().bind(property);
                }

                /*
                 * TableView columns
                 */
                else if (node instanceof TableColumn<?, ?> tableColumn) {
                    tableColumn.textProperty().bind(property);
                }

                /*
                 * TreeTableView columns
                 */
                else if (node instanceof TreeTableColumn<?, ?> treeTableColumn) {
                    treeTableColumn.textProperty().bind(property);
                }

                /*
                 * ComboBox / DatePicker / Spinner
                 */
                else if (node instanceof ComboBoxBase<?> comboBoxBase) {
                    comboBoxBase.promptTextProperty().bind(property);
                }

                /*
                 * ChoiceBox
                 */
                else if (node instanceof ChoiceBox<?> choiceBox) {
                    choiceBox.accessibleTextProperty().bind(property);
                }

                /*
                 * Menu / MenuItem
                 */
                else if (node instanceof MenuItem menuItem) {
                    menuItem.textProperty().bind(property);
                }

                /*
                 * Tabs
                 */
                else if (node instanceof Tab tab) {
                    tab.textProperty().bind(property);
                }

                /*
                 * Tooltip
                 */
                else if (node instanceof Tooltip tooltip) {
                    tooltip.textProperty().bind(property);
                }

                /*
                 * TitledPane
                 */
                else if (node instanceof TitledPane titledPane) {
                    titledPane.textProperty().bind(property);
                }

                /*
                 * Accordion
                 */
                else if (node instanceof Accordion accordion) {
                    for (TitledPane pane : accordion.getPanes()) {
                        if (pane.getId() != null) {
                            pane.textProperty().bind(
                                  localizationService.getStringProperty(pane.getId())
                            );
                        }
                    }
                }

                else {
                    throw new UtilityException(ExceptionLevel.ERROR, "Unsupported node type for localization: " + node.getClass().getName());
                }

            } catch (IllegalAccessException e) {
                throw new UtilityException(ExceptionLevel.ERROR, "Localization binding failed for field: " + field.getName(), e);
            }
        }
    }
}