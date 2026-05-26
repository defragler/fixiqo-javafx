package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.views.controllers.*;

import javafx.fxml.*;
import javafx.scene.control.*;

public class StoragePageController extends ControllerBase implements IRoutable {
    @FXML
    private TextField searchField;

    @FXML
    private TreeTableView storageTable;

    @Override
    protected void onInit() {

    }

    @Override
    public void onNavigate(Object parameter) {

    }
}
