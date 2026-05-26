package com.defragler.fixiqo.views.controllers.modals;

import com.defragler.fixiqo.entities.*;
import com.defragler.fixiqo.entities.contexts.employee.*;
import com.defragler.fixiqo.entities.enums.*;
import com.defragler.fixiqo.exceptions.ServiceException;
import com.defragler.fixiqo.exceptions.enums.ExceptionLevel;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.utilities.ImageConverter;
import com.defragler.fixiqo.views.controllers.*;

import java.io.*;
import javafx.fxml.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.stage.*;

public class EmployeeModalWindowController  extends ControllerBase implements IModal {
    @FXML
    private ImageView avatarPreview;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField emailField;
    @FXML
    private ComboBox<UserRoleEnum> roleField;
    
    @FXML
    private TableView requestsTable;
    @FXML
    private TableColumn requestsIdColumn;
    @FXML
    private TableColumn requestsStatusColumn;
    @FXML
    private TableColumn requestsDateColumn;

    private IUserService userService;
    private IImageService imageService;
    
    private EmployeeModalContext contextData;
    private byte[] avatarData;

    @Override
    protected void onInit() {
        userService = context.get(IUserService.class);
        imageService = context.get(IImageService.class);
        
        roleField.getItems().setAll(UserRoleEnum.values());
        roleField.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(UserRoleEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getName());
            }
        });
        roleField.setButtonCell(roleField.getCellFactory().call(null));
    }

    @Override
    public void onOpen(Object parameter) {
        contextData = (EmployeeModalContext) parameter;

        if (contextData.isEditMode()) {
            User user = contextData.getUser();
            avatarData = user.getAvatar();

            if (avatarData == null) {
                avatarData = imageService.getDefaultAvatar();
            }

            avatarPreview.setImage(ImageConverter.fromBytes(avatarData));
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            roleField.setValue(UserRoleEnum.fromId(user.getRole()));
        }
    }

    @FXML
    private void save() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String email = emailField.getText();
        UserRoleEnum role = roleField.getValue();

        User result;

        if (contextData.isEditMode()) {
            User existing = contextData.getUser();

            result = userService.update(
                  existing.getId(),
                  username,
                  password,
                  email,
                  role.getId(),
                  existing.getAvatar(),
                  existing.getIsActive()
            );

        } else {
            result = userService.create(
                  username,
                  password,
                  email,
                  role.getId(),
                  avatarData
            );
        }

        if (contextData.getOnSave() != null) {
            contextData.getOnSave().accept(result);
        }

        if (contextData.getOnClose() != null) {
            contextData.getOnClose().run();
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

        avatarData = imageService.loadImage(file.getAbsolutePath());
        avatarPreview.setImage(ImageConverter.fromBytes(avatarData));

        try {
            avatarData = imageService.loadImage(file.getAbsolutePath());
            avatarPreview.setImage(ImageConverter.fromBytes(avatarData));
        } catch (ServiceException e) {
            throw new ServiceException(ExceptionLevel.ERROR, "Image converting to bytes[] failed",e);
        }
    }
}
