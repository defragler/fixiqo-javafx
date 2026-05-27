package com.defragler.fixiqo.views.controllers.pages;

import atlantafx.base.controls.*;
import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.services.enums.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import java.util.*;
import javafx.beans.value.*;
import javafx.event.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;

public class SettingsPageController extends ControllerBase implements IRoutable {
    @Inject
    private LocalizationBinder localizationBinder;

    @Localized("settings-page.language-field")
    @FXML
    private Label languageLabel;

    @Localized("settings-page.language-field")
    @FXML
    private ComboBox<Locale> languageField;

    @Localized("settings-page.theme-label")
    @FXML
    private Label themeLabel;

    @Localized("settings-page.theme-switch-light")
    @FXML
    private ToggleButton lightThemeButton;

    @Localized("settings-page.theme-switch-auto")
    @FXML
    private ToggleButton autoThemeButton;

    @Localized("settings-page.theme-switch-dark")
    @FXML
    private ToggleButton darkThemeButton;

    @Localized("settings-page.account-label")
    @FXML
    private Label accountLabel;

    @Localized("settings-page.logout-button")
    @FXML
    private Button logoutButton;

    @Localized("settings-page.auto-login-switch")
    @FXML
    private ToggleSwitch autologinToggle;

    private ILocalizationService localizationService;
    private ISessionService sessionService;
    private IThemeService themeService;

    private ToggleGroup themeGroup;
    
    private final ChangeListener<Toggle> themeListener =
          (obs, o, n) -> {
              if (n == null) return;

              if (n == lightThemeButton) {
                  themeService.setTheme(ThemeMode.LIGHT);
              } else if (n == autoThemeButton) {
                  themeService.setTheme(ThemeMode.AUTO);
              } else if (n == darkThemeButton) {
                  themeService.setTheme(ThemeMode.DARK);
              }
          };

    @Override
    protected void onInit() {
        sessionService = context.get(ISessionService.class);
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
    public void onNavigate(Object parameter) {

    }

    private void initThemeSwitcher() {
        themeGroup.selectedToggleProperty().addListener(themeListener);
    }

    private void syncThemeState() {
        ThemeMode mode = themeService.getCurrentTheme();

        themeGroup.selectedToggleProperty().removeListener(themeListener);

        switch (mode) {
            case LIGHT -> themeGroup.selectToggle(lightThemeButton);
            case AUTO -> themeGroup.selectToggle(autoThemeButton);
            case DARK -> themeGroup.selectToggle(darkThemeButton);
        }

        themeGroup.selectedToggleProperty().addListener(themeListener);
    }

    private void initLanguageSwitcher() {

        languageField.getItems().setAll(
              localizationService.getSupportedLocales()
        );

        languageField.setValue(
              localizationService.getLocale()
        );

        languageField.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Locale item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    return;
                }

                setText(item.getDisplayLanguage(item));
            }
        });

        languageField.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Locale item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    return;
                }

                setText(item.getDisplayLanguage(item));
            }
        });

        languageField.valueProperty().addListener(
              (obs, oldLocale, newLocale) -> {

                  if (newLocale == null) {
                      return;
                  }

                  if (Objects.equals(oldLocale, newLocale)) {
                      return;
                  }

                  localizationService.setLocale(newLocale);
              }
        );
    }

    @FXML
    private void logout(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        
        sessionService.logout(stage);
        themeService.applyCurrentTheme();
    }
}
