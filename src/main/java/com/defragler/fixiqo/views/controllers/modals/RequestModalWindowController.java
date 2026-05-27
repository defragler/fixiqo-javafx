package com.defragler.fixiqo.views.controllers.modals;

import com.defragler.fixiqo.annotaions.*;
import com.defragler.fixiqo.entities.*;
import com.defragler.fixiqo.entities.contexts.request.*;
import com.defragler.fixiqo.entities.enums.*;
import com.defragler.fixiqo.exceptions.*;
import com.defragler.fixiqo.exceptions.enums.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.utilities.*;
import com.defragler.fixiqo.views.controllers.*;

import java.time.*;
import java.time.format.*;
import java.util.*;
import javafx.collections.*;
import javafx.fxml.*;
import javafx.scene.control.*;

public class RequestModalWindowController extends ControllerBase implements IModal {
    @Inject
    private LocalizationBinder localizationBinder;

    @Localized("request-modal-window.details-label")
    @FXML
    private Label detailsLabel;

    @Localized("request-modal-window.details-date-field")
    @FXML
    private Label requestDateLabel;
    
    @Localized("request-modal-window.details-date-field")
    @FXML
    private DatePicker detailsDateField;

    @Localized("request-modal-window.details-id-field")
    @FXML
    private Label requestIdLabel;

    @Localized("request-modal-window.details-id-field")
    @FXML
    private TextField detailsIdField;

    @Localized("request-modal-window.client-label")
    @FXML
    private Label clientsLabel;

    @Localized("request-modal-window.client-name-field")
    @FXML
    private Label clientNameLabel;

    @Localized("request-modal-window.client-name-field")
    @FXML
    private ComboBox<Client> clientNameField;

    @Localized("request-modal-window.client-number-field")
    @FXML
    private Label clientNumberLabel;

    @Localized("request-modal-window.client-number-field")
    @FXML
    private TextField clientNumberField;

    @Localized("request-modal-window.device-label")
    @FXML
    private Label deviceLabel;

    @Localized("request-modal-window.device-type-field")
    @FXML
    private Label deviceTypeLabel;

    @Localized("request-modal-window.device-type-field")
    @FXML
    private ComboBox<DeviceTypeEnum> deviceTypeField;

    @Localized("request-modal-window.device-manufacturer-field")
    @FXML
    private Label deviceManufacturerLabel;

    @Localized("request-modal-window.device-manufacturer-field")
    @FXML
    private ComboBox<String> deviceBrandField;

    @Localized("request-modal-window.device-model-field")
    @FXML
    private Label deviceModelLabel;

    @Localized("request-modal-window.device-model-field")
    @FXML
    private TextField deviceModelField;

    @Localized("request-modal-window.device-serial-field")
    @FXML
    private Label deviceSerialLabel;

    @Localized("request-modal-window.device-serial-field")
    @FXML
    private TextField deviceSerialField;

    @Localized("request-modal-window.description-label")
    @FXML
    private Label descriptionLabel;

    @Localized("request-modal-window.description-field")
    @FXML
    private TextArea descriptionField;

    @Localized("request-modal-window.accessories-label")
    @FXML
    private Label accessoriesLabel;

    @Localized("request-modal-window.status-label")
    @FXML
    private Label statusLabel;

    @FXML
    private TableView<RequestStatusHistory> statusTable;

    @Localized("request-modal-window.status-table-status-column")
    @FXML
    private TableColumn<RequestStatusHistory, Long> statusColumn;

    @Localized("request-modal-window.status-table-date-column")
    @FXML
    private TableColumn<RequestStatusHistory, Long> dateColumn;

    @Localized("request-modal-window.options-materials-label")
    @FXML
    private Label optionsMaterialsLabel;

    @Localized("request-modal-window.tab-options")
    @FXML
    private Tab optionsTab;
    
    @FXML
    private TableView<Option> optionsTable;

    @Localized("request-modal-window.tab-options-table-name-column")
    @FXML
    private TableColumn<Option, String> optionsNameColumn;

    @Localized("request-modal-window.tab-options-table-price-column")
    @FXML
    private TableColumn<Option, Double> optionsPriceColumn;

    @Localized("request-modal-window.tab-materials")
    @FXML
    private Tab materialsTab;
    
    @FXML
    private TableView<Part> materialsTable;

    @Localized("request-modal-window.tab-materials-table-name-column")
    @FXML
    private TableColumn<Part, String> materialsNameColumn;

    @Localized("request-modal-window.tab-materials-table-price-column")
    @FXML
    private TableColumn<Part, Double> materialsPriceColumn;

    @Localized("request-modal-window.total-label")
    @FXML
    private Label totalLabel;

    @Localized("request-modal-window.save-button")
    @FXML
    private Button saveButton;

    @Localized("request-modal-window.cancel-button")
    @FXML
    private Button cancelButton;

    private IRequestsService requestsService;
    private IClientsService clientsService;
    private IDeviceService deviceService;

    private RequestModalContext contextData;

    private List<Client> clients;
    private List<Device> devices;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    protected void onInit() {
        requestsService = context.get(IRequestsService.class);
        clientsService = context.get(IClientsService.class);
        deviceService = context.get(IDeviceService.class);
        localizationBinder.bind(this);

        clients = clientsService.getAll();
        devices = deviceService.getAll();

        loadDeviceTypes();
        clientAutocomplete();
        deviceAutocomplete();
        initTables();
    }

    @Override
    public void onOpen(Object parameter) {
        contextData = (RequestModalContext) parameter;

        if (contextData.isEditMode()) {
            loadData(contextData.getRequest());
        } else {
            detailsDateField.setValue(LocalDate.now());
        }
    }

    private void initTables() {
        dateColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleLongProperty(c.getValue().getId()).asObject());
        statusColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleLongProperty(c.getValue().getStatusId()).asObject());

        optionsNameColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDescription()));
        optionsPriceColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()).asObject());

        materialsNameColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDescription()));
        materialsPriceColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()).asObject());
    }

    private void loadData(Request r) {
        detailsDateField.setValue(
              Instant.ofEpochSecond(r.getDateReceived())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
        );
        detailsIdField.setText(String.valueOf(r.getId()));
        
        descriptionField.setText(r.getDescription());

        clientsService.getById(r.getClientId()).ifPresent(c -> {
            clientNameField.getEditor().setText(c.getFullName());
            clientNumberField.setText(c.getPhoneNumber());
        });

        deviceService.getById(r.getDeviceId()).ifPresent(d -> {
            deviceTypeField.getItems().setAll(DeviceTypeEnum.values());
            deviceTypeField.setValue(DeviceTypeEnum.fromId((int) d.getDeviceTypeId()));
            deviceBrandField.getEditor().setText(d.getBrand());
            deviceModelField.setText(d.getModel());
            deviceSerialField.setText(d.getImeiOrSdn());
        });
    }
    
    private void clientAutocomplete() {
        clientNameField.setEditable(true);

        ObservableList<Client> data = FXCollections.observableArrayList(clients);
        clientNameField.setItems(data);

        clientNameField.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Client client) {
                return client == null ? "" : client.getFullName();
            }

            @Override
            public Client fromString(String string) {
                return data.stream()
                      .filter(c -> c.getFullName().equalsIgnoreCase(string))
                      .findFirst()
                      .orElse(null);
            }
        });

        clientNameField.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getFullName());
            }
        });

        clientNameField.getEditor().textProperty().addListener((obs, old, val) -> {
            if (contextData.isEditMode()) return;

            if (val == null || val.isBlank()) {
                clientNameField.setItems(data);
                return;
            }

            List<Client> filtered = data.stream()
                  .filter(c -> c.getFullName().toLowerCase().contains(val.toLowerCase()))
                  .toList();

            clientNameField.setItems(FXCollections.observableArrayList(filtered));
            clientNameField.show();
        });

        clientNameField.setOnAction(e -> {
            Client selected = clientNameField.getValue();
            if (selected != null) {
                clientNumberField.setText(selected.getPhoneNumber());
            }
        });
    }

    private void deviceAutocomplete() {
        deviceBrandField.setEditable(true);

        List<String> brands = devices.stream()
              .map(Device::getBrand)
              .filter(Objects::nonNull)
              .distinct()
              .toList();

        ObservableList<String> data = FXCollections.observableArrayList(brands);
        deviceBrandField.setItems(data);

        deviceBrandField.getEditor().textProperty().addListener((obs, old, val) -> {
            if (contextData.isEditMode()) return;

            if (val == null || val.isBlank()) {
                deviceBrandField.setItems(data);
                return;
            }

            List<String> filtered = data.stream()
                  .filter(b -> b.toLowerCase().contains(val.toLowerCase()))
                  .toList();

            deviceBrandField.setItems(FXCollections.observableArrayList(filtered));
            deviceBrandField.show();
        });

        deviceBrandField.setOnAction(e -> {
            String selected = deviceBrandField.getValue();
            if (selected != null) {
                deviceBrandField.getEditor().setText(selected);
            }
        });
    }

    private void loadDeviceTypes() {
        deviceTypeField.getItems().setAll(DeviceTypeEnum.values());

        deviceTypeField.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(DeviceTypeEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getType());
            }
        });

        deviceTypeField.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(DeviceTypeEnum item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getType());
            }
        });
    }
    
    @FXML
    private void save() {
        try {
            validate();

            String fullName = clientNameField.getEditor().getText();
            String phone = clientNumberField.getText();

            DeviceTypeEnum type = deviceTypeField.getValue();
            String brand = deviceBrandField.getEditor().getText();
            String model = deviceModelField.getText();
            String serial = deviceSerialField.getText();

            String description = descriptionField.getText();
            long dateReceived = detailsDateField.getValue()
                  .atStartOfDay(ZoneId.systemDefault())
                  .toEpochSecond();

            if (contextData.isEditMode()) {

                Request result = contextData.getRequest();
                result.setDescription(description);
                result.setDateReceived(
                      detailsDateField.getValue()
                            .atStartOfDay(ZoneId.systemDefault())
                            .toEpochSecond()
                );

                requestsService.update(result);

                if (contextData.getOnSave() != null) {
                    contextData.getOnSave().accept(result);
                }

            } else {
                requestsService.createRequestWithClient(
                      fullName,
                      phone,
                      type.getId(),
                      brand,
                      model,
                      serial,
                      description,
                      dateReceived
                );

                if (contextData.getOnSave() != null) {
                    contextData.getOnSave().accept(null);
                }
            }

            cancel();

        } catch (ServiceException ex) {
            showError(ex.getUiMessage());
        } catch (Exception ex) {
            showError("Unexpected error: " + ex.getMessage());
        }
    }

    @FXML
    private void cancel() {
        if (contextData != null && contextData.getOnClose() != null) {
            contextData.getOnClose().run();
        }
    }
    
    // --- HELPERS ---
    private void validate() {
        if (clientNameField.getEditor().getText().isBlank()) {
            throw new ServiceException(ExceptionLevel.WARNING,"Client name is required");
        }

        if (clientNumberField.getText().isBlank()) {
            throw new ServiceException(ExceptionLevel.WARNING,"Phone number is required");
        }

        if (deviceTypeField.getValue() == null) {
            throw new ServiceException(ExceptionLevel.WARNING,"Device type is required");
        }

        if (deviceBrandField.getEditor().getText().isBlank()) {
            throw new ServiceException(ExceptionLevel.WARNING,"Brand is required");
        }

        if (deviceModelField.getText().isBlank()) {
            throw new ServiceException(ExceptionLevel.WARNING,"Model is required");
        }
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Validation error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}