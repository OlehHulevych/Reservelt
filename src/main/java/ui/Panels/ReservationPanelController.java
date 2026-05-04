package ui.Panels;

import DTOs.ReservationDTO;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.ReservationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.GuestService;
import service.ReservationService;
import service.RoomService;
import ui.ReservationController;
import util.CalendarGridPane;
import util.TableFactory;

import java.time.LocalDate;
import java.time.YearMonth;

public class ReservationPanelController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationPanelController.class);

    private ReservationService reservationService;
    private RoomService        roomService;
    private GuestService       guestService;
    private CalendarGridPane   calendarGrid;
    private Label              monthLabel;

    @FXML private TextField resSearchField;
    @FXML private DatePicker resFromDate;
    @FXML private DatePicker resToDate;
    @FXML private TableView<ReservationDTO>              reservationTable;
    @FXML private TableColumn<ReservationDTO, Integer>   colResId;
    @FXML private TableColumn<ReservationDTO, String>    colResGuest;
    @FXML private TableColumn<ReservationDTO, String>    colResRoom;
    @FXML private TableColumn<ReservationDTO, LocalDate> colResCheckIn;
    @FXML private TableColumn<ReservationDTO, LocalDate> colResCheckOut;
    @FXML private TableColumn<ReservationDTO, ReservationStatus> colResStatus;
    @FXML private TableColumn<ReservationDTO, Void>      colResActions;
    @FXML private VBox calendarContainer;

    @FXML
    public void initialize() {
        setupReservationTable();
        setupCalendar();
    }

    public void setReservationService(ReservationService reservationService) {
        this.reservationService = reservationService;
        reservationTable.setItems(reservationService.getReservations());
        reservationService.getReservations().addListener(
                (ListChangeListener<ReservationDTO>) change ->
                        calendarGrid.refresh(reservationService.getReservations())
        );
        reservationService.loadAll();
    }

    public void setRoomService(RoomService roomService) {
        this.roomService = roomService;
    }

    public void setGuestService(GuestService guestService) {
        this.guestService = guestService;
    }

    private void setupReservationTable() {
        colResId.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().id()));
        colResGuest.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().guestName()));
        colResRoom.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().number()));
        colResCheckIn.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().checkIn()));
        colResCheckOut.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().checkOut()));
        colResStatus.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().status()));

        colResId.setCellFactory(col -> TableFactory.darkCell(
                item -> String.valueOf(item), "-fx-text-fill: #7a7570;"));
        colResGuest.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-text-fill: #f0ece4;"));
        colResRoom.setCellFactory(col -> TableFactory.darkCell(
                item -> item, "-fx-font-weight: bold; -fx-text-fill: #c9a84c;"));
        colResCheckIn.setCellFactory(col -> TableFactory.darkCell(
                item -> item.toString(), "-fx-text-fill: #f0ece4;"));
        colResCheckOut.setCellFactory(col -> TableFactory.darkCell(
                item -> item.toString(), "-fx-text-fill: #f0ece4;"));

        colResStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(ReservationStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(status.name());
                    String color = switch (status) {
                        case CONFIRMED -> "#4caf82";
                        case PENDING   -> "#c9874c";
                        case CANCELLED -> "#7a7570";
                        case COMPLETED -> "#7a7570";
                    };
                    setStyle("-fx-text-fill: " + color +
                            "; -fx-font-weight: 500; -fx-background-color: transparent;");
                }
            }
        });

        colResActions.setCellValueFactory(data -> new SimpleObjectProperty<>(null));
        colResActions.setCellFactory(col -> new TableCell<>() {
            private final Button statusBtn = new Button("⟳");
            private final Button cancelBtn = new Button("✕");
            private final HBox   box       = new HBox(6, statusBtn, cancelBtn);

            {
                statusBtn.getStyleClass().add("btn-icon");
                cancelBtn.getStyleClass().addAll("btn-icon", "btn-icon-delete");
                box.setAlignment(Pos.CENTER_LEFT);

                statusBtn.setOnAction(e -> {
                    int index = getIndex();
                    if (index < 0 || index >= getTableView().getItems().size()) return;
                    onChangeStatus(getTableView().getItems().get(index));
                });

                cancelBtn.setOnAction(e -> {
                    int index = getIndex();
                    if (index < 0 || index >= getTableView().getItems().size()) return;
                    onDeleteReservation(getTableView().getItems().get(index));
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setStyle("-fx-background-color: transparent;");
                setGraphic(empty ? null : box);
            }
        });

        reservationTable.setRowFactory(tv -> TableFactory.darkRow());
        reservationTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void setupCalendar() {
        calendarGrid = new CalendarGridPane(YearMonth.now());

        monthLabel = new Label(calendarGrid.getMonthTitle());
        monthLabel.getStyleClass().add("calendar-title");

        Button prevBtn = new Button("‹");
        Button nextBtn = new Button("›");
        prevBtn.getStyleClass().add("btn-ghost");
        nextBtn.getStyleClass().add("btn-ghost");
        prevBtn.setStyle("-fx-font-size: 14px; -fx-padding: 2 8 2 8;");
        nextBtn.setStyle("-fx-font-size: 14px; -fx-padding: 2 8 2 8;");

        prevBtn.setOnAction(e -> {
            calendarGrid.prevMonth();
            monthLabel.setText(calendarGrid.getMonthTitle());
        });
        nextBtn.setOnAction(e -> {
            calendarGrid.nextMonth();
            monthLabel.setText(calendarGrid.getMonthTitle());
        });

        HBox calHeader = new HBox(8, prevBtn, monthLabel, nextBtn);
        calHeader.setAlignment(Pos.CENTER_LEFT);

        VBox calendarCard = new VBox(10, calHeader, calendarGrid);
        calendarCard.getStyleClass().add("calendar-card");

        calendarContainer.getChildren().add(calendarCard);

        calendarGrid.setDayClickHandler(date -> {
            resFromDate.setValue(date);
            resToDate.setValue(date.plusDays(6));
            onFilterReservations();
            logger.info("Calendar day clicked: {}", date);
        });
    }

    @FXML
    private void onFilterReservations() {
        LocalDate from = resFromDate.getValue();
        LocalDate to   = resToDate.getValue();

        if (from != null && to != null) {
            if (from.isAfter(to)) {
                showError("Invalid dates", "From date must be before To date.");
                return;
            }
            reservationService.loadByDateRange(from, to);
        } else {
            reservationService.loadAll();
        }
    }

    @FXML
    private void onResSearch() {
        String query = resSearchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            reservationTable.setItems(reservationService.getReservations());
            return;
        }
        reservationTable.setItems(reservationService.getReservations().filtered(r ->
                r.number().toLowerCase().contains(query) ||
                        r.guestName().toLowerCase().contains(query)));
    }

    @FXML
    private void onNewReservation() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/reservation_form.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("New Reservation");
            dialog.setScene(new Scene(loader.load()));
            dialog.setResizable(false);

            ReservationController controller = loader.getController();
            controller.setReservationService(reservationService);
            controller.setRoomService(roomService);
            controller.setGuestList(guestService.getGuests());
            controller.setStage(dialog);

            dialog.showAndWait();
        } catch (Exception e) {
            logger.error("Failed to open reservation form", e);
        }
    }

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
                getClass().getResource("/css/style.css").toExternalForm());
        dialog.getDialogPane().setStyle(
                "-fx-background-color: #181818; -fx-border-color: #2a2a2a; -fx-border-width: 1px;");
        dialog.getDialogPane().lookup(".header-panel").setStyle(
                "-fx-background-color: #181818;");
        dialog.getDialogPane().lookup(".header-panel .label").setStyle(
                "-fx-text-fill: #f0ece4; -fx-font-size: 13px;");
        dialog.getDialogPane().lookup(".content.label").setStyle(
                "-fx-text-fill: #7a7570; -fx-font-size: 12px;");
        dialog.getDialogPane().lookupAll(".button").forEach(node ->
                node.setStyle(
                        "-fx-background-color: #c9a84c; -fx-text-fill: #0f0f0f;" +
                                "-fx-font-weight: 500; -fx-background-radius: 6px;" +
                                "-fx-padding: 7 14 7 14; -fx-cursor: hand;"));

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        if (cancelButton != null) {
            cancelButton.setStyle(
                    "-fx-background-color: transparent; -fx-border-color: #2a2a2a;" +
                            "-fx-border-width: 1px; -fx-border-radius: 6px;" +
                            "-fx-text-fill: #7a7570; -fx-padding: 7 14 7 14; -fx-cursor: hand;");
        }

        dialog.showAndWait().ifPresent(newStatus -> {
            if (newStatus != dto.status()) {
                reservationService.changeStatus(dto.id(), newStatus);
                logger.info("Reservation {} status changed to {}", dto.id(), newStatus);
            }
        });
    }

    private void onDeleteReservation(ReservationDTO dto) {
        boolean confirmed = showConfirm(
                "Delete Reservation",
                "Delete reservation #" + dto.id() + "?",
                "This action cannot be undone."
        );
        if (confirmed) reservationService.remove(dto);
    }

    private boolean showConfirm(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait().map(btn -> btn == ButtonType.OK).orElse(false);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}