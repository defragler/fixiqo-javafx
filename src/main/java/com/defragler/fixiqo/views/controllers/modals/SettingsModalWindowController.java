package com.defragler.fixiqo.views.controllers.modals;

import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.services.enums.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import java.util.*;
import javafx.beans.value.*;
import javafx.fxml.*;
import javafx.scene.control.*;

public class SettingsModalWindowController extends ControllerBase implements IModal {
    @Inject
    private LocalizationBinder localizationBinder;
    
    @Localized("settings-modal-window.language-field")
    @FXML
    private Label languageLabel;

    @Localized("settings-modal-window.language-field")
    @FXML
    private ComboBox<Locale> languageField;
    
    @Localized("settings-modal-window.theme-label")
    @FXML
    private Label themeLabel;

    @Localized("settings-modal-window.theme-switch-light")
    @FXML
    private ToggleButton lightThemeButton;

    @Localized("settings-modal-window.theme-switch-auto")
    @FXML
    private ToggleButton autoThemeButton;

    @Localized("settings-modal-window.theme-switch-dark")
    @FXML
    private ToggleButton darkThemeButton;

    @Localized("settings-modal-window.save-button")
    @FXML
    private Button saveButton;

    private IThemeService themeService;
    private ILocalizationService localizationService;

    private ToggleGroup themeGroup;
    private ThemeMode selectedMode;

    private Runnable onSave;

    private final ChangeListener<Toggle> themeListener =
          (obs, o, n) -> {
              if (n == null) return;

              if (n == lightThemeButton) {
                  selectedMode = ThemeMode.LIGHT;
              } else if (n == autoThemeButton) {
                  selectedMode = ThemeMode.AUTO;
              } else if (n == darkThemeButton) {
                  selectedMode = ThemeMode.DARK;
              }
          };

    @Override
    protected void onInit() {
        themeService = context.get(IThemeService.class);
        localizationService = context.get(ILocalizationService.class);
        localizationBinder.bind(this);

        themeGroup = new ToggleGroup();

        lightThemeButton.setToggleGroup(themeGroup);
        autoThemeButton.setToggleGroup(themeGroup);
        darkThemeButton.setToggleGroup(themeGroup);

        initLanguageSwitcher();
        initThemeSwitcher();
        syncThemeState();
    }

    @Override
    public void onOpen(Object parameter) {
        if (parameter instanceof Runnable runnable) {
            this.onSave = runnable;
        }
    }

    private void initThemeSwitcher() {
        themeGroup.selectedToggleProperty().addListener(themeListener);
    }

    private void syncThemeState() {
        ThemeMode mode = themeService.getCurrentTheme();
        selectedMode = mode;

        themeGroup.selectedToggleProperty().removeListener(themeListener);

        switch (mode) {
            case LIGHT -> themeGroup.selectToggle(lightThemeButton);
            case AUTO -> themeGroup.selectToggle(autoThemeButton);
            case DARK -> themeGroup.selectToggle(darkThemeButton);
        }

        themeGroup.selectedToggleProperty().addListener(themeListener);
    }

    private void initLanguageSwitcher() {

        languageField.getItems().clear();

        for (Locale locale :
              localizationService.getSupportedLocales()) {

            languageField.getItems().add(locale);
        }

        languageField.setValue(
              localizationService.getLocale()
        );

        languageField.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Locale item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getDisplayLanguage(item));
                }
            }
        });

        languageField.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Locale item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getDisplayLanguage(item));
                }
            }
        });
    }

    @FXML
    private void save() {
        Locale selectedLocale = languageField.getValue();

        if (selectedMode != null) {
            themeService.setTheme(selectedMode);
        }

        if (selectedLocale != null) {
            localizationService.setLocale(selectedLocale);
        }

        if (onSave != null) {
            onSave.run();
        }
    }
}
