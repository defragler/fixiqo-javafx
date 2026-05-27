package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import javafx.application.*;
import javafx.fxml.*;
import javafx.scene.control.*;

public class InformationPageController extends ControllerBase implements IRoutable {
    @Inject
    private LocalizationBinder localizationBinder;
    
    @Localized("information-page.about-program-label")
    @FXML
    private Label aboutProgramLabel;
    
    @Localized("information-page.about-program-description")
    @FXML
    private TextArea aboutProgramDescription;
    
    @Localized("information-page.version-label")
    @FXML
    private Label versionLabel;
    
    @Localized("information-page.links-label")
    @FXML
    private Label linksLabel;
    
    private HostServices hostServices;
    
    @Override
    protected void onInit() {
        localizationBinder.bind(this);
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
