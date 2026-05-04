package ui;
import DTOs.ReservationDTO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import model.ReservationStatus;
import model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import service.AuthorizationService;
import service.GuestService;
import service.ReservationService;
import service.RoomService;
import ui.Panels.GuestPanelController;
import ui.Panels.ReservationPanelController;

import util.ClockService;


import java.io.IOException;



import java.util.List;

public class MainController {

    @FXML private javafx.scene.Node reservation;
    @FXML private ReservationPanelController reservationController;
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    @FXML private javafx.scene.Node guest;
    @FXML private GuestPanelController guestController;


    private RoomService        roomService;
    private UserRepository userRepo;
    private ReservationService reservationService;
    private AuthorizationService        authService;
    private ClockService       clockService;
    private GuestService guestService;
    private StaffController staffController;
    @FXML private RoomController roomController;
    

    @FXML private Label clockLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userInitialsLabel;


    @FXML private Button navReservations;
    @FXML private Button navGuests;
    @FXML private Button navStaff;
    @FXML private Button navRooms;
    @FXML private Button tabRooms;
    @FXML private Button tabReservations;
    @FXML private Button tabGuests;
    @FXML private Button tabStaff;





    @FXML private VBox staffPanel;


    @FXML private javafx.scene.Node room;





    private Runnable onRegisterSuccess;


    @FXML
    public void initialize() {

        showPanel("rooms");

    }



    public void setRoomService(RoomService roomService) {
        this.roomService = roomService;
        roomController.setRoomService(roomService);
        reservationController.setRoomService(roomService);

        
    }

    public void setOnRegisterSuccess(Runnable onRegisterSuccess){
        this.onRegisterSuccess = onRegisterSuccess;
    }



    public void setUserRepo(UserRepository userRepo){

        this.userRepo = userRepo;
        setupStaffPanel();
    }

    public void setGuestService(GuestService guestService){
        this.guestService = guestService;
        guestController.setGuestService(guestService);
        guestController.setReservationService(reservationService);
        reservationController.setGuestService(guestService);
    }

    private void applyRolePermission(){
        boolean isAdmin = authService.isAdmin();
        navStaff.setVisible(isAdmin);
        navStaff.setManaged(isAdmin);
        tabStaff.setVisible(isAdmin);
        tabStaff.setManaged(isAdmin);


        logger.info("Permission applied for {} ", authService.getLoggedInUser());
    }

    public void setReservationService(ReservationService reservationService) {
        this.reservationService = reservationService;
        reservationController.setReservationService(reservationService);
    }

    public void setAuthService(AuthorizationService authService) {
        this.authService = authService;
        if (authService.getLoggedInUser() != null) {
            String username = authService.getLoggedInUser().username();
            userNameLabel.setText(username);
            userInitialsLabel.setText(buildInitials(username));
            applyRolePermission();
        }
    }

    public void setClockService(ClockService clockService) {
        this.clockService = clockService;
        clockService.start(clockLabel);
    }
    @FXML
    private void onChangeStatus(ReservationDTO dto) {
        ChoiceDialog<ReservationStatus> dialog = new ChoiceDialog<>(
                dto.status(),
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED,
                ReservationStatus.COMPLETED
        );
        dialog.setTitle("Change Status");
        dialog.setHeaderText("Reservation #" + dto.id() + " — " + dto.guestName());
        dialog.setContentText("Select new status:");

        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm()
        );

        dialog.getDialogPane().setStyle(
                "-fx-background-color: #181818;" +
                        "-fx-border-color: #2a2a2a;" +
                        "-fx-border-width: 1px;"
        );

        dialog.getDialogPane().lookup(".header-panel").setStyle(
                "-fx-background-color: #181818;"
        );
        dialog.getDialogPane().lookup(".header-panel .label").setStyle(
                "-fx-text-fill: #f0ece4; -fx-font-size: 13px;"
        );

        dialog.getDialogPane().lookup(".content.label").setStyle(
                "-fx-text-fill: #7a7570; -fx-font-size: 12px;"
        );

        dialog.getDialogPane().lookupAll(".button").forEach(node ->
                node.setStyle(
                        "-fx-background-color: #c9a84c;" +
                                "-fx-text-fill: #0f0f0f;" +
                                "-fx-font-weight: 500;" +
                                "-fx-background-radius: 6px;" +
                                "-fx-padding: 7 14 7 14;" +
                                "-fx-cursor: hand;"
                )
        );

        Button cancelButton = (Button) dialog.getDialogPane()
                .lookupButton(ButtonType.CANCEL);
        if (cancelButton != null) {
            cancelButton.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-border-color: #2a2a2a;" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 6px;" +
                            "-fx-text-fill: #7a7570;" +
                            "-fx-padding: 7 14 7 14;" +
                            "-fx-cursor: hand;"
            );
        }

        dialog.showAndWait().ifPresent(newStatus -> {
            if (newStatus != dto.status()) {
                reservationService.changeStatus(dto.id(), newStatus);
                logger.info("Reservation {} status changed to {}", dto.id(), newStatus);
            }
        });
    }




    private void setupStaffPanel() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/staff.fxml")
            );
            VBox staffContent = loader.load();
            staffPanel.getChildren().clear();
            staffPanel.getChildren().add(staffContent);

            staffController = loader.getController();
            staffController.setAuthorizationService(authService);
            staffController.setUserRepository(userRepo);




        } catch (Exception e) {
            logger.error("Failed to load staff panel", e);
        }
    }



    @FXML private void onNavRooms()        { showPanel("rooms"); }
    @FXML private void onNavReservations() { showPanel("reservations"); }
    @FXML private void onNavGuests()       { showPanel("guests"); }
    @FXML
    private void onNavStaff() {
        if (!authService.isAdmin()) {
            logger.warn("Access denied — staff panel requires admin role");
            showError("Access Denied", "Only administrators can access staff management.");
            return;
        }
        showPanel("staff");
    }

    private void showPanel(String panel) {
        setPanel(room, false);              // fx:id="room"
        setPanel(reservation, false);
        setPanel(guest, false);
        setPanel(staffPanel, false);

        List.of(tabRooms, tabReservations, tabGuests, tabStaff,
                        navRooms, navReservations, navGuests, navStaff)
                .forEach(b -> b.getStyleClass().remove("active"));

        switch (panel) {
            case "rooms" -> {
                setPanel(room, true);
                tabRooms.getStyleClass().add("active");
                navRooms.getStyleClass().add("active");
            }
            case "reservations" -> {
                setPanel(reservation, true);
                tabReservations.getStyleClass().add("active");
                navReservations.getStyleClass().add("active");
            }
            case "guests" -> {
                setPanel(guest, true);
                tabGuests.getStyleClass().add("active");
                navGuests.getStyleClass().add("active");
            }
            case "staff" -> {
                setPanel(staffPanel, true);
                tabStaff.getStyleClass().add("active");
                navStaff.getStyleClass().add("active");
            }
        }
    }

    private void setPanel(javafx.scene.Node panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }



    

    private void onDeleteRoom(Room room) {
        boolean confirmed = showConfirm(
                "Delete Room",
                "Delete room " + room.number() + "?",
                "This will permanently delete the room and all its photos."
        );
        if (confirmed) {
            roomService.remove(room);
        }
    }
    





    private void openMainScreen(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/main.fxml")
            );
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("ReserveIt");

            MainController controller = loader.getController();
            controller.setAuthService(authService);
            controller.setRoomService(roomService);
            controller.setUserRepo(userRepo);
            controller.setReservationService(reservationService);
            controller.setClockService(clockService);
            controller.setGuestService(guestService);
        } catch (Exception e) {
            logger.error("Failed to load main screen", e);
        }
    }

    @FXML
    private void onLogout() throws IOException {
        if (clockService != null) clockService.stop();
        if (authService  != null) authService.logout();

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/login.fxml")
            );

            Stage stage = (Stage) clockLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 800, 600));
            stage.setTitle("ReserveIt — Login");

            LoginController controller = loader.getController();
            controller.setAuthService(authService);
            controller.setOnLoginSuccess(() -> openMainScreen(stage)); // <-- this was missing
        } catch (Exception e) {
            logger.error("Failed to load login screen", e);
        }
    }



    private boolean showConfirm(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait()
                .map(btn -> btn == ButtonType.OK)
                .orElse(false);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String buildInitials(String username) {
        String[] parts = username.split("[._ ]");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)).toUpperCase()
                    + String.valueOf(parts[1].charAt(0)).toUpperCase();
        }
        return username.substring(0, Math.min(2, username.length())).toUpperCase();
    }
}