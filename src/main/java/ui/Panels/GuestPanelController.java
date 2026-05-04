package ui.Panels;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Guest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.GuestService;
import service.ReservationService;
import ui.GuestController;
import util.TableFactory;

public class GuestPanelController {

    private static final Logger logger = LoggerFactory.getLogger(GuestPanelController.class);

    private GuestService       guestService;
    private ReservationService reservationService;

    @FXML private TextField        guestSearchField;
    @FXML private TableView<Guest> guestTable;
    @FXML private TableColumn<Guest, String> colGuestName;
    @FXML private TableColumn<Guest, String> colGuestEmail;
    @FXML private TableColumn<Guest, String> colGuestPhone;
    @FXML private TableColumn<Guest, Void>   colGuestAct;

    @FXML
    public void initialize() {
        setupGuestTable();
    }

    public void setGuestService(GuestService guestService) {
        this.guestService = guestService;
        guestTable.setItems(guestService.getGuests());
        guestService.loadAll();
    }

    public void setReservationService(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    private void setupGuestTable() {
        colGuestName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().name()));
        colGuestEmail.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().email()));
        colGuestPhone.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().phone()));

        colGuestName.setCellFactory(col  -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #f0ece4;"));
        colGuestEmail.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #7a7570;"));
        colGuestPhone.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #7a7570;"));

        colGuestAct.setCellValueFactory(data -> new SimpleObjectProperty<>(null));
        colGuestAct.setCellFactory(col -> TableFactory.deleteCell(
                (guest, index) -> onDeleteGuest(guest)));

        guestTable.setRowFactory(tv -> TableFactory.darkRow());
        guestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    @FXML
    private void onAddGuest() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/guest_form.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Add guest");
            dialog.setScene(new Scene(loader.load()));
            dialog.setResizable(false);

            GuestController guestController = loader.getController();
            guestController.setGuestService(guestService);
            guestController.setStage(dialog);
            dialog.showAndWait();
        } catch (Exception e) {
            logger.error("Failed to open guest form", e);
        }
    }

    @FXML
    private void onGuestSearch() {
        String query = guestSearchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            guestTable.setItems(guestService.getGuests());
            return;
        }
        guestTable.setItems(guestService.getGuests().filtered(g ->
                g.name().toLowerCase().contains(query) ||
                        g.email().toLowerCase().contains(query) ||
                        g.phone().contains(query)));
    }

    private void onDeleteGuest(Guest guest) {
        boolean confirmed = showConfirm(
                "Delete guest " + guest.name() + "?"
        );
        if (confirmed) {
            logger.info("Deleting guest {}", guest.id());
            guestService.remove(guest);
            if (reservationService != null) reservationService.loadAll();
        }
    }

    private boolean showConfirm(String header) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Guest");
        alert.setHeaderText(header);
        alert.setContentText("All reservation history will remain.");
        return alert.showAndWait().map(btn -> btn == ButtonType.OK).orElse(false);
    }
}