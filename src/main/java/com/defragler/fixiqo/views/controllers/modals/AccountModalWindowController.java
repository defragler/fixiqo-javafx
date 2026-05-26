package com.defragler.fixiqo.views.controllers.modals;

import com.defragler.fixiqo.entities.*;
import com.defragler.fixiqo.entities.contexts.*;
import com.defragler.fixiqo.exceptions.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import java.io.*;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.stage.*;

public class AccountModalWindowController extends ControllerBase implements IModal {
    @FXML
    private ImageView avatarPreview;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField emailField;
    @FXML
    private Label errorLabel;

    private IUserService userService;
    private IImageService imageService;

    private AccountContext contextData;
    private byte[] avatarData;

    @Override
    protected void onInit() {
        userService = context.get(IUserService.class);
        imageService = context.get(IImageService.class);
    }

    @Override
    public void onOpen(Object parameter) {
        contextData = (AccountContext) parameter;

        if (contextData != null && contextData.getUser() != null) {
            var user = contextData.getUser();
            avatarData = user.getAvatar();

            if (avatarData == null) {
                avatarData = imageService.getDefaultAvatar();
            }
            
            avatarPreview.setImage(ImageConverter.fromBytes(avatarData));
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
        }
    }

    @FXML
    private void save() {
        try {
            var user = contextData.getUser();

            String username = usernameField.getText();
            String password = passwordField.getText();
            String email = emailField.getText();

            User updated = userService.update(
                  user.getId(),
                  username,
                  password,
                  email,
                  user.getRole(),
                  avatarData,
                  user.getIsActive()
            );

            if (contextData.getOnSave() != null) {
                contextData.getOnSave().accept(updated);
            }

            if (contextData.getOnClose() != null) {
                contextData.getOnClose().run();
            }

        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setOpacity(1);
        }
    }

    @FXML
    private void cancel() {
        if (contextData != null && contextData.getOnClose() != null) {
            contextData.getOnClose().run();
        }
    }

    @FXML
    private void loadImage() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
              new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );

        File file = chooser.showOpenDialog(null);

        if (file == null) return;

        try {
            avatarData = imageService.loadImage(file.getAbsolutePath());
            avatarPreview.setImage(ImageConverter.fromBytes(avatarData));
        } catch (ServiceException e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
        }
    }
}