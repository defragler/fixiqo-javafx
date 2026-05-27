package com.defragler.fixiqo.views.controllers.modals;

import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import javafx.application.*;
import javafx.fxml.*;
import javafx.scene.control.Label;

public class InformationModalWindowController extends ControllerBase implements IModal {
    @Inject
    private LocalizationBinder localizationBinder;
    
    @Localized("information-modal-window.description-label")
    @FXML
    private Label descriptionLabel;
    
    @Localized("information-modal-window.links-label")
    @FXML
    private Label linksLabel;
    
    private HostServices hostServices;

    @Override
    protected void onInit() {
        hostServices = context.get(HostServices.class);
        localizationBinder.bind(this);
    }
    
    @Override
    public void onOpen(Object parameter) {

    }

    @FXML
    private void openGitHub() {
        hostServices.showDocument(System.getenv("LINK_GITHUB"));
    }

    @FXML
    private void openInstagram() {
        hostServices.showDocument(System.getenv("LINK_INSTAGRAM"));
    }

    @FXML
    private void openDiscord() {
        hostServices.showDocument(System.getenv("LINK_DISCORD"));
    }
}