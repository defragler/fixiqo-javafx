package com.defragler.fixiqo.views.controllers.modals;

import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.entities.*;
import com.defragler.fixiqo.entities.contexts.client.*;
import com.defragler.fixiqo.entities.enums.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javafx.beans.property.*;
import javafx.fxml.*;
import javafx.scene.control.*;

public class ClientModalWindowController extends ControllerBase implements IModal {
    @Inject
    private LocalizationBinder localizationBinder;

    @Localized("client-modal-window.client-label")
    @FXML
    private Label clientLabel;
    
    @Localized("client-modal-window.name-field")
    @FXML
    private Label clientNameLabel;
    
    @Localized("client-modal-window.name-field")
    @FXML
    private TextField clientNameField;

    @Localized("client-modal-window.number-field")
    @FXML
    private Label clientNumberLabel;

    @Localized("client-modal-window.number-field")
    @FXML
    private TextField clientNumberField;
    
    @Localized("client-modal-window.devices-label")
    @FXML
    private Label devicesLabel;

    @FXML
    private TableView<Device> devicesTable;

    @Localized("client-modal-window.table-device-manufacturer-column")
    @FXML
    private TableColumn<Device, String> deviceManufacturerColumn;

    @Localized("client-modal-window.table-device-model-column")
    @FXML
    private TableColumn<Device, String> deviceModelColumn;
    
    @Localized("client-modal-window.requests-label")
    @FXML
    private Label requestsLabel;

    @FXML
    private TableView<Request> requestsTable;

    @Localized("client-modal-window.table-request-id-column")
    @FXML
    private TableColumn<Request, Number> requestsIdColumn;

    @Localized("client-modal-window.table-request-status-column")
    @FXML
    private TableColumn<Request, String> requestsStatusColumn;

    @Localized("client-modal-window.table-request-date-column")
    @FXML
    private TableColumn<Request, String> requestsDateColumn;

    @Localized("client-modal-window.actions-label")
    @FXML
    private Label actionsLabel;

    @Localized("client-modal-window.save-button")
    @FXML
    private Button saveButton;

    @Localized("client-modal-window.cancel-button")
    @FXML
    private Button cancelButton;

    private IClientsService clientsService;
    private IDeviceService deviceService;
    private IRequestsService requestsService;
    
    private ClientModalContext contextData;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    protected void onInit() {
        clientsService = context.get(IClientsService.class);
        deviceService = context.get(IDeviceService.class);
        requestsService = context.get(IRequestsService.class);
        localizationBinder.bind(this);

        initTables();
    }

    @Override
    public void onOpen(Object parameter) {
        contextData = (ClientModalContext) parameter;

        if (contextData.isEditMode()) {
            Client client = contextData.getClient();

            clientNameField.setText(client.getFullName());
            clientNumberField.setText(client.getPhoneNumber());

            loadData(client.getId());
        }
    }
    
    private void initTables() {
        // --- REQUESTS ---
        requestsIdColumn.setCellValueFactory(data ->
              new SimpleLongProperty(data.getValue().getId()));

        requestsStatusColumn.setCellValueFactory(data ->
              new SimpleStringProperty(
                    RequestStatusEnum
                          .fromId(data.getValue().getStatusId())
                          .toString()
              ));

        requestsDateColumn.setCellValueFactory(data ->
              new SimpleStringProperty(
                    formatDate(data.getValue().getDateReceived())
              ));

        // --- DEVICES ---
        deviceManufacturerColumn.setCellValueFactory(data ->
              new SimpleStringProperty(data.getValue().getBrand()));

        deviceModelColumn.setCellValueFactory(data ->
              new SimpleStringProperty(data.getValue().getModel()));
    }

    private void loadData(long clientId) {
        // --- REQUESTS ---
        var requests = requestsService.getByClientId(clientId);
        requestsTable.getItems().setAll(requests);

        // --- DEVICES ---
        var devices = requests.stream()
              .map(r -> deviceService.getById(r.getDeviceId()).orElse(null))
              .filter(Objects::nonNull)
              .distinct()
              .toList();

        devicesTable.getItems().setAll(devices);
    }

    @FXML
    private void save() {
        String name = clientNameField.getText();
        String phone = clientNumberField.getText();

        Client result;

        if (contextData.isEditMode()) {
            Client existing = contextData.getClient();

            result = clientsService.update(
                  existing.getId(),
                  name,
                  phone
            );

        } else {
            result = clientsService.create(
                  name,
                  phone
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

    // ---------------- HELPERS ----------------

    private String formatDate(long epoch) {
        return Instant.ofEpochSecond(epoch)
              .atZone(ZoneId.systemDefault())
              .toLocalDateTime()
              .format(formatter);
    }
}