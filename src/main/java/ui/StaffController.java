package ui;

import DTOs.StaffDTO;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Staff;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import service.AuthorizationService;
import util.TableFactory;

public class StaffController {

    private static final Logger logger = LoggerFactory.getLogger(StaffController.class);

    @FXML private TextField            staffSearchField;
    @FXML private TableView<StaffDTO>  staffTable;
    @FXML private TableColumn<StaffDTO, String> colUsername;
    @FXML private TableColumn<StaffDTO, String> colEmail;
    @FXML private TableColumn<StaffDTO, String> colPhone;
    @FXML private TableColumn<StaffDTO, String> colRole;
    @FXML private TableColumn<StaffDTO, Void>   colActions;

    private UserRepository               userRepository;
    private final ObservableList<StaffDTO>     staffList = FXCollections.observableArrayList();
    private AuthorizationService        authorizationService;
    private Runnable onRegisterSuccess;

    @FXML
    public void initialize() {
        setupTable();
    }


    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
        staffTable.setItems(staffList);
        loadAll();
    }

    public void setOnRegisterSuccess(Runnable onRegisterSuccess){
        this.onRegisterSuccess = onRegisterSuccess;
    }

    public void setAuthorizationService(AuthorizationService authorizationService){
        this.authorizationService = authorizationService;
    }


    private void setupTable() {
        colUsername.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().username())
        );
        colEmail.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().email())
        );
        colPhone.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().phone())
        );
        colRole.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().position())
        );

        colUsername.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #f0ece4; -fx-font-weight: 500;"
        ));
        colEmail.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #7a7570;"
        ));
        colPhone.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #7a7570;"
        ));

        // role badge with colour
        colRole.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String role, boolean empty) {
                super.updateItem(role, empty);
                if (empty || role == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(role);
                    String color = role.equalsIgnoreCase("Admin") ||
                            role.equalsIgnoreCase("ADMIN")
                            ? "#c9a84c"
                            : "#4caf82";
                    setStyle("-fx-text-fill: " + color +
                            "; -fx-font-weight: 500; -fx-background-color: transparent;");
                }
            }
        });

        colActions.setCellValueFactory(data ->
                new SimpleObjectProperty<>(null)
        );
        colActions.setCellFactory(col -> TableFactory.deleteCell(
                (dto, index) -> onDeleteStaff(dto)
        ));

        staffTable.setRowFactory(tv -> TableFactory.darkRow());
        staffTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );
    }


    private void loadAll() {
        userRepository.findAll()
                .thenAccept(list -> javafx.application.Platform.runLater(() -> {
                    if (list != null) {
                        staffList.setAll(list);
                        logger.info("Loaded {} staff members", list.size());
                    } else {
                        staffList.clear();
                        logger.warn("No staff members found");
                    }
                }))
                .exceptionally(e -> {
                    logger.error("Failed to load staff", e);
                    return null;
                });
    }



    @FXML
    private void onAddStaff() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/registration.fxml")
            );
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Add Staff Member");
            dialog.setResizable(false);

            Scene scene = new Scene(loader.load(), 800, 600);
            dialog.setScene(scene);

            RegistrationController controller = loader.getController();
            controller.setUserRepository(userRepository);
            controller.setAuthorizationService(authorizationService);
            controller.setOnRegisterSuccess(onRegisterSuccess);


            controller.setOnRegisterSuccess(() ->
                    javafx.application.Platform.runLater(this::loadAll)
            );

            dialog.showAndWait();
            dialog.close();

        } catch (Exception e) {
            logger.error("Failed to open registration form", e);
        }
    }

    @FXML
    private void onSearch() {
        String query = staffSearchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            staffTable.setItems(staffList);
            return;
        }
        staffTable.setItems(
                staffList.filtered(s ->
                        s.username().toLowerCase().contains(query) ||
                                s.email().toLowerCase().contains(query) ||
                                s.position().toLowerCase().contains(query)
                )
        );
    }

    private void onDeleteStaff(StaffDTO dto) {
        Staff loggedIn = authorizationService.getLoggedInUser();
        if (loggedIn != null && loggedIn.username().equals(dto.username())) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setTitle("Action Denied");
            warning.setHeaderText("You cannot delete your own account.");
            warning.setContentText("Please ask another admin to remove your account.");
            warning.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Staff");
        alert.setHeaderText("Delete " + dto.username() + "?");
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                userRepository.findByUsername(dto.username())
                        .thenAccept(optUser -> {
                            optUser.ifPresent(staff -> userRepository.delete(staff.id())
                                    .thenAccept(success ->
                                            javafx.application.Platform.runLater(() -> {
                                                if (success) {
                                                    staffList.remove(dto);
                                                    logger.info("Staff {} deleted", dto.username());
                                                }
                                            })
                                    ));
                        });
            }
        });
    }
}