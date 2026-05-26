package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.views.controllers.*;

import javafx.fxml.*;
import javafx.scene.web.*;

public class BrowserPageController extends ControllerBase implements IRoutable {
    @FXML
    private WebView webView;
    
    private WebEngine webEngine;

    @Override
    protected void onInit() {
        webEngine = webView.getEngine();
        webEngine.load("https://www.google.com");
    }
    
    @Override
    public void onNavigate(Object parameter) {

    }
}
