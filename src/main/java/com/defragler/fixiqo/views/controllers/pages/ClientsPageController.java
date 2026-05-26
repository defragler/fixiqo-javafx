package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.entities.*;
import com.defragler.fixiqo.entities.contexts.client.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.views.controllers.*;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.fxml.*;
import javafx.scene.control.*;

public class ClientsPageController extends ControllerBase implements IRoutable<ClientsPageContext> {
    @FXML
    private TextField searchField;

    @FXML
    private TableView<Client> clientsTable;
    @FXML
    private TableColumn<Client, Long> clientsIdColumn;
    @FXML
    private TableColumn<Client, String> clientsNameColumn;
    @FXML
    private TableColumn<Client, String> clientsPhoneColumn;

    private IClientsService clientsService;

    private ObservableList<Client> masterData;
    private FilteredList<Client> filteredData;
    
    private ClientsPageContext contextActions;

    @Override
    protected void onInit() {
        clientsService = context.get(IClientsService.class);

        initTable();
        loadData();
        setupFiltering();
    }

    @Override
    public void onNavigate(ClientsPageContext parameter) {
        this.contextActions = parameter;
    }

    @FXML
    private void add() {
        if (contextActions != null) {
            contextActions.getOnAdd().run();
        }
    }

    @FXML
    private void edit() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null && contextActions != null) {
            contextActions.getOnEdit().accept(selected);
        }
    }

    @FXML
    private void delete() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null && contextActions != null) {
            contextActions.getOnDelete().accept(selected);
            loadData();
        }
    }

    @FXML
    private void search() {
        applyFilters();
    }

    // ---------------- TABLE ----------------

    private void initTable() {
        clientsIdColumn.setCellValueFactory(data ->
              new SimpleObjectProperty<>(data.getValue().getId())
        );

        clientsNameColumn.setCellValueFactory(data ->
              new SimpleStringProperty(data.getValue().getFullName())
        );

        clientsPhoneColumn.setCellValueFactory(data ->
              new SimpleStringProperty(data.getValue().getPhoneNumber())
        );
    }

    // ---------------- DATA ----------------

    private void loadData() {
        masterData = FXCollections.observableArrayList(clientsService.getAll());
        filteredData = new FilteredList<>(masterData, p -> true);
        clientsTable.setItems(filteredData);
        
        Platform.runLater(() -> clientsTable.requestFocus());
    }

    // ---------------- FILTERING ----------------

    private void setupFiltering() {

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            applyFilters();
        });
    }

    private void applyFilters() {

        String search = searchField.getText();

        filteredData.setPredicate(client -> {

            boolean matchesSearch = true;

            if (search != null && !search.isBlank()) {

                String lower = search.toLowerCase();

                matchesSearch =
                      client.getFullName().toLowerCase().contains(lower) ||
                            client.getPhoneNumber().toLowerCase().contains(lower);
            }

            return matchesSearch;
        });
    }
}
