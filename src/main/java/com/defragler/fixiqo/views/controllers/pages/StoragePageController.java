package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.annotaions.Inject;
import com.defragler.fixiqo.annotaions.Localized;
import com.defragler.fixiqo.utilities.LocalizationBinder;
import com.defragler.fixiqo.views.controllers.*;

import javafx.fxml.*;
import javafx.scene.control.*;

public class StoragePageController extends ControllerBase implements IRoutable {
    @Inject
    private LocalizationBinder localizationBinder;

    @Localized("storage-page.add-button")
    @FXML
    private Button addButton;

    @Localized("storage-page.edit-button")
    @FXML
    private Button editButton;

    @Localized("storage-page.delete-button")
    @FXML
    private Button deleteButton;

    @Localized("storage-page.search-field")
    @FXML
    private TextField searchField;

    @Localized("storage-page.search-button")
    @FXML
    private Button searchButton;

    @FXML
    private TreeTableView storageTable;
    
    @Localized("storage-page.table-storage-type-column")
    @FXML
    private TreeTableColumn tableTypeColumn;

    @Localized("storage-page.table-storage-name-column")
    @FXML
    private TreeTableColumn tableNameColumn;

    @Localized("storage-page.table-storage-price-column")
    @FXML
    private TreeTableColumn tablePriceColumn;

    @Override
    protected void onInit() {
        localizationBinder.bind(this);
    }

    @Override
    public void onNavigate(Object parameter) {

    }
}
