package ui;

import DTOs.ReservationDTO;
import Requests.GuestRequest;
import Requests.ReservationRequest;
import model.Guest;
import model.Room;
import model.ReservationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.ReservationService;
import service.RoomService;

import java.time.LocalDate;

public class ReservationController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);

    // ── services ──────────────────────────────────────────────
    private ReservationService reservationService;
    private RoomService        roomService;
    private Stage              stage;

    // ── fxml fields ───────────────────────────────────────────
    @FXML private ComboBox<Guest>             guestCombo;
    @FXML private ComboBox<Room>              roomCombo;
    @FXML private DatePicker                  checkInPicker;
    @FXML private DatePicker                  checkOutPicker;
    @FXML private ComboBox<ReservationStatus> statusCombo;
    @FXML private Label                       errorLabel;

    // ══════════════════════════════════════════════════════════
    // INITIALIZE
    // ══════════════════════════════════════════════════════════

    @FXML
    public void initialize() {
        setupStatusCombo();
        setupDateValidation();
        hideError();
    }

    // ══════════════════════════════════════════════════════════
    // SERVICE INJECTION
    // ══════════════════════════════════════════════════════════

    public void setReservationService(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    public void setRoomService(RoomService roomService) {
        this.roomService = roomService;
        // populate room combo from service ObservableList
        roomCombo.setItems(roomService.getRooms());
        roomCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Room room, boolean empty) {
                super.updateItem(room, empty);
                setText(empty || room == null
                        ? null
                        : room.number() + " — " + room.type() +
                        " (" + room.capacity() + " guests, " +
                        room.pricePerNight() + " CZK)");
            }
        });
        roomCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Room room, boolean empty) {
                super.updateItem(room, empty);
                setText(empty || room == null
                        ? "Select room"
                        : room.number() + " — " + room.type());
            }
        });
    }

    public void setGuestList(javafx.collections.ObservableList<Guest> guests) {
        guestCombo.setItems(guests);
        guestCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Guest guest, boolean empty) {
                super.updateItem(guest, empty);
                setText(empty || guest == null
                        ? null
                        : guest.name() + " — " + guest.email());
            }
        });
        guestCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Guest guest, boolean empty) {
                super.updateItem(guest, empty);
                setText(empty || guest == null
                        ? "Select guest"
                        : guest.name());
            }
        });
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    // ══════════════════════════════════════════════════════════
    // SETUP
    // ══════════════════════════════════════════════════════════

    private void setupStatusCombo() {
        statusCombo.setItems(FXCollections.observableArrayList(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED,
                ReservationStatus.COMPLETED
        ));
        statusCombo.setValue(ReservationStatus.PENDING);

        // display friendly label
        statusCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ReservationStatus status, boolean empty) {
                super.updateItem(status, empty);
                setText(empty || status == null ? null : status.name());
                if (status != null) {
                    String color = switch (status) {
                        case CONFIRMED -> "#4caf82";
                        case PENDING   -> "#c9874c";
                        case CANCELLED -> "#7a7570";
                        case COMPLETED -> "#7a7570";
                    };
                    setStyle("-fx-text-fill: " + color + ";");
                }
            }
        });
    }

    private void setupDateValidation() {
        // check-in must be today or later
        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(1));

        // auto-advance checkout when check-in changes
        checkInPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && checkOutPicker.getValue() != null) {
                if (!checkOutPicker.getValue().isAfter(newVal)) {
                    checkOutPicker.setValue(newVal.plusDays(1));
                }
            }
        });

        // disable past dates in check-in picker
        checkInPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(date.isBefore(LocalDate.now()));
            }
        });

        // disable dates before check-in in check-out picker
        checkOutPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate checkIn = checkInPicker.getValue();
                if (checkIn != null) {
                    setDisable(!date.isAfter(checkIn));
                }
            }
        });
    }

    // ══════════════════════════════════════════════════════════
    // ACTIONS
    // ══════════════════════════════════════════════════════════

    @FXML
    private void onConfirm() {
        if (!validate()) return;

        Guest     guest    = guestCombo.getValue();
        Room      room     = roomCombo.getValue();
        LocalDate checkIn  = checkInPicker.getValue();
        LocalDate checkOut = checkOutPicker.getValue();

        // check for conflicts before saving
        if (hasConflict(room, checkIn, checkOut)) {
            showError("Room " + room.number() +
                    " is already booked for the selected dates.");
            return;
        }

        ReservationRequest dto = new ReservationRequest(
                checkIn,checkOut,guest.id(), room.id()
        );

        reservationService.create(dto)
                .thenAccept(result -> Platform.runLater(() -> {
                    if (result.isPresent()) {
                        logger.info("Reservation created for guest {} room {}",
                                guest.name(), room.number());
                        closeDialog();
                    } else {
                        showError("Failed to create reservation. Please try again.");
                    }
                }))
                .exceptionally(e -> {
                    Platform.runLater(() ->
                            showError("Unexpected error: " + e.getMessage())
                    );
                    logger.error("Failed to save reservation");
                    return null;
                });
    }

    @FXML
    private void onCancel() {
        closeDialog();
    }



    private boolean validate() {
        hideError();

        if (guestCombo.getValue() == null) {
            showError("Please select a guest.");
            return false;
        }
        if (roomCombo.getValue() == null) {
            showError("Please select a room.");
            return false;
        }
        if (checkInPicker.getValue() == null) {
            showError("Please select a check-in date.");
            return false;
        }
        if (checkOutPicker.getValue() == null) {
            showError("Please select a check-out date.");
            return false;
        }
        if (!checkOutPicker.getValue().isAfter(checkInPicker.getValue())) {
            showError("Check-out must be after check-in.");
            return false;
        }
        if (checkInPicker.getValue().isBefore(LocalDate.now())) {
            showError("Check-in cannot be in the past.");
            return false;
        }

        return true;
    }


    private boolean hasConflict(Room room, LocalDate checkIn, LocalDate checkOut) {
        return reservationService.getReservations().stream()
                .anyMatch(r ->
                        r.roomId() == room.id() &&
                                r.status() != ReservationStatus.CANCELLED &&
                                checkIn.isBefore(r.checkOut()) &&
                                checkOut.isAfter(r.checkIn())
                );
    }



    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void closeDialog() {
        if (stage != null) {
            stage.close();
        }
    }
}