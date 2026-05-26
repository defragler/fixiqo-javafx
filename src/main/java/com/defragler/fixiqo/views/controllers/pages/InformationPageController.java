package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.views.controllers.*;

import javafx.application.*;
import javafx.fxml.*;

public class InformationPageController extends ControllerBase implements IRoutable {
    private HostServices hostServices;
    
    @Override
    protected void onInit() {
        hostServices = context.get(HostServices.class);
    }

    @Override
    public void onNavigate(Object parameter) {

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
