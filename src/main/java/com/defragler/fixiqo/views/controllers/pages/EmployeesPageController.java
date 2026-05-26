package com.defragler.fixiqo.views.controllers.pages;

import com.defragler.fixiqo.entities.*;
import com.defragler.fixiqo.entities.contexts.employee.EmployeesPageContext;
import com.defragler.fixiqo.entities.enums.*;
import com.defragler.fixiqo.services.interfaces.*;
import com.defragler.fixiqo.views.controllers.*;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.fxml.*;
import javafx.scene.control.*;

public class EmployeesPageController extends ControllerBase implements IRoutable<EmployeesPageContext> {
    @FXML
    private TextField searchField;
    
    @FXML
    private TabPane roleTabs;
    @FXML
    private Tab tabAll;
    @FXML
    private Tab tabAdministrators;
    @FXML
    private Tab tabManagers;
    @FXML
    private Tab tabEmployees;

    @FXML private TableView<User> employeesTable;
    @FXML private TableColumn<User, Long> employeeIdColumn;
    @FXML private TableColumn<User, String> employeeUsernameColumn;
    @FXML private TableColumn<User, String> employeeEmailColumn;
    @FXML private TableColumn<User, String> employeeRoleColumn;
    @FXML private TableColumn<User, String> employeeStatusColumn;

    private IUserService userService;

    private ObservableList<User> masterData;
    private FilteredList<User> filteredData;

    private EmployeesPageContext contextActions;
    
    @Override
    protected void onInit() {
        userService = context.get(IUserService.class);

        initTable();
        loadData();
        setupFiltering();
    }

    @Override
    public void onNavigate(EmployeesPageContext parameter) {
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
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected != null && contextActions != null) {
            contextActions.getOnEdit().accept(selected);
        }
    }

    @FXML
    private void delete() {
        User selected = employeesTable.getSelectionModel().getSelectedItem();
        if (selected != null && contextActions != null) {
            contextActions.getOnDelete().accept(selected);
            loadData();
        }
    }

    @FXML
    private void search() {
        applyFilters();
    }

    private void initTable() {
        employeeIdColumn.setCellValueFactory(data ->
              new SimpleObjectProperty<>(data.getValue().getId())
        );

        employeeUsernameColumn.setCellValueFactory(data ->
              new SimpleStringProperty(data.getValue().getUsername())
        );

        employeeEmailColumn.setCellValueFactory(data ->
              new SimpleStringProperty(data.getValue().getEmail())
        );

        employeeRoleColumn.setCellValueFactory(data -> {
            String role = UserRoleEnum
                  .fromId(data.getValue().getRole())
                  .toString();

            return new SimpleStringProperty(role);
        });

        employeeStatusColumn.setCellValueFactory(data -> {
            boolean isActive = data.getValue().getIsActive();
            String active = isActive ? "Active" : "Deactive";

            return new SimpleStringProperty(active);
        });
    }

    private void loadData() {
        masterData = FXCollections.observableArrayList(userService.getAll());
        filteredData = new FilteredList<>(masterData, p -> true);
        employeesTable.setItems(filteredData);

        Platform.runLater(() -> employeesTable.requestFocus());
    }

    private void setupFiltering() {
        roleTabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            applyFilters();
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            applyFilters();
        });
    }

    private void applyFilters() {

        String search = searchField.getText();
        Tab selectedTab = roleTabs.getSelectionModel().getSelectedItem();

        filteredData.setPredicate(user -> {

            // --- ROLE FILTER ---
            boolean matchesRole = switch (selectedTab.getId()) {

                case "tabAdministrators" ->
                      user.getRole() == UserRoleEnum.ADMINISTRATOR.getId();

                case "tabManagers" ->
                      user.getRole() == UserRoleEnum.MANAGER.getId();

                case "tabEmployees" ->
                      user.getRole() == UserRoleEnum.EMPLOYEE.getId();

                default -> true; // tabAll
            };

            // --- SEARCH FILTER ---
            boolean matchesSearch = true;

            if (search != null && !search.isBlank()) {
                String lower = search.toLowerCase();

                matchesSearch =
                      user.getUsername().toLowerCase().contains(lower) ||
                            user.getEmail().toLowerCase().contains(lower);
            }

            return matchesRole && matchesSearch;
        });
    }
}
