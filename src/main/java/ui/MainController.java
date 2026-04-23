package ui;

import DTOs.ReservationDTO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Guest;
import model.Reservation;
import model.ReservationStatus;
import model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.AuthorizationService;
import service.GuestService;
import service.ReservationService;
import service.RoomService;
import util.CalendarGridPane;
import util.ClockService;

import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    private RoomService        roomService;
    private ReservationService reservationService;
    private AuthorizationService        authService;
    private ClockService       clockService;
    private GuestService guestService;

    @FXML private Label clockLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userInitialsLabel;

    @FXML private Button navRooms;
    @FXML private Button navReservations;
    @FXML private Button navGuests;
    @FXML private Button tabRooms;
    @FXML private Button tabReservations;
    @FXML private Button tabGuests;


    @FXML private HBox roomsPanel;
    @FXML private VBox reservationsPanel;
    @FXML private VBox guestsPanel;

    @FXML private Label statTotal;
    @FXML private Label statAvailable;
    @FXML private Label statOccupied;
    @FXML private Label statPending;

    @FXML private TextField          roomSearchField;
    @FXML private TableView<Room>    roomTable;
    @FXML private TableColumn<Room, String>  colRoomNumber;
    @FXML private TableColumn<Room, String>  colRoomType;
    @FXML private TableColumn<Room, Integer> colRoomCap;
    @FXML private TableColumn<Room, Double>  colRoomPrice;
    @FXML private TableColumn<Room, Integer> colRoomPhotos;
    @FXML private TableColumn<Room, Void>    colRoomActions;

    @FXML private VBox             roomFormPanel;
    @FXML private Label            formTitle;
    @FXML private TextField        roomNumberField;
    @FXML private ComboBox<String> roomTypeCombo;
    @FXML private TextField        roomCapacityField;
    @FXML private TextField        roomPriceField;
    @FXML private Button           selectPhotosBtn;
    @FXML private Label            photosSelectedLabel;
    @FXML private Button           saveRoomBtn;

    @FXML private TextField               resSearchField;
    @FXML private DatePicker              resFromDate;
    @FXML private DatePicker              resToDate;
    @FXML private TableView<ReservationDTO>  reservationTable;
    @FXML private TableColumn<ReservationDTO, Integer>           colResId;
    @FXML private TableColumn<ReservationDTO, String>            colResGuest;
    @FXML private TableColumn<ReservationDTO, String>            colResRoom;
    @FXML private TableColumn<ReservationDTO, LocalDate>         colResCheckIn;
    @FXML private TableColumn<ReservationDTO, LocalDate>         colResCheckOut;
    @FXML private TableColumn<ReservationDTO, ReservationStatus> colResStatus;
    @FXML private TableColumn<ReservationDTO, Void>              colResActions;

    @FXML private TextField        guestSearchField;
    @FXML private TableView<Guest> guestTable;
    @FXML private TableColumn<Guest, String> colGuestName;
    @FXML private TableColumn<Guest, String> colGuestEmail;
    @FXML private TableColumn<Guest, String> colGuestPhone;
    @FXML private TableColumn<Guest, Void>   colGuestAct;

    private CalendarGridPane calendarGrid;
    private Label            monthLabel;

    private List<File> selectedPhotos = new ArrayList<>();
    private Room       selectedRoom   = null;
    private boolean    isEditMode     = false;


    @FXML
    public void initialize() {
        setupRoomTable();
        setupReservationTable();
        setupGuestTable();
        setupRoomTypeCombo();
        setupCalendar();
        showPanel("rooms");
    }



    public void setRoomService(RoomService roomService) {
        this.roomService = roomService;
        roomTable.setItems(roomService.getRooms());

        roomService.getRooms().addListener(
                (ListChangeListener<Room>) change -> updateStats()
        );

        roomService.loadAll();
        updateStats();
    }

    public void setGuestService(GuestService guestService){
        this.guestService = guestService;
        guestTable.setItems(guestService.getGuests());
        guestService.loadAll();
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

    public void setAuthService(AuthorizationService authService) {
        this.authService = authService;
        if (authService.getLoggedInUser() != null) {
            String username = authService.getLoggedInUser().username();
            userNameLabel.setText(username);
            userInitialsLabel.setText(buildInitials(username));
        }
    }

    public void setClockService(ClockService clockService) {
        this.clockService = clockService;
        clockService.start(clockLabel);
    }


    private void setupRoomTable() {

        colRoomNumber.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().number()
                )
        );
        colRoomType.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().type()
                )
        );
        colRoomCap.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().capacity()
                )
        );
        colRoomPrice.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().pricePerNight()
                )
        );
        colRoomPhotos.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().photoList().size()
                )
        );

        // gold room number
        colRoomNumber.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item);
                    setStyle(
                            "-fx-font-weight: bold;" +
                                    "-fx-text-fill: #c9a84c;" +
                                    "-fx-font-size: 15px;" +
                                    "-fx-background-color: transparent;"
                    );
                }
            }
        });

        colRoomType.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #f0ece4; -fx-background-color: transparent;");
                }
            }
        });

        colRoomCap.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(String.valueOf(item));
                    setStyle("-fx-text-fill: #f0ece4; -fx-background-color: transparent;");
                }
            }
        });

        colRoomPrice.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item + " CZK");
                    setStyle("-fx-text-fill: #f0ece4; -fx-background-color: transparent;");
                }
            }
        });

        colRoomPhotos.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(String.valueOf(item));
                    setStyle("-fx-text-fill: #7a7570; -fx-background-color: transparent;");
                }
            }
        });

        // action buttons
        colRoomActions.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("✎");
            private final Button deleteBtn = new Button("✕");
            private final HBox   box       = new HBox(6, editBtn, deleteBtn);

            {
                editBtn.getStyleClass().add("btn-icon");
                deleteBtn.getStyleClass().addAll("btn-icon", "btn-icon-delete");
                box.setAlignment(Pos.CENTER_LEFT);

                editBtn.setOnAction(e -> {
                    Room room = getTableView().getItems().get(getIndex());
                    onEditRoom(room);
                });
                deleteBtn.setOnAction(e -> {
                    Room room = getTableView().getItems().get(getIndex());
                    onDeleteRoom(room);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setStyle("-fx-background-color: transparent;");
                setGraphic(empty ? null : box);
            }
        });

        roomTable.setRowFactory(tv -> {
            TableRow<Room> row = new TableRow<>();
            row.selectedProperty().addListener((obs, wasSelected, isSelected) ->
                    row.setStyle(isSelected
                            ? "-fx-background-color: rgba(201,168,76,0.08);"
                            : "-fx-background-color: #181818;")
            );
            return row;
        });

        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void setupReservationTable() {
        colResId.setCellValueFactory(new PropertyValueFactory<>("id"));

        colResGuest.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().guestName() != null
                                ? data.getValue().guestName() : "—"
                )
        );

        colResRoom.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().number() != null
                                ? data.getValue().number() : "—"
                )
        );

        colResCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        colResCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        colResStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // coloured status text
        colResStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(ReservationStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status.name());
                    String color = switch (status) {
                        case CONFIRMED -> "#4caf82";
                        case PENDING   -> "#c9874c";
                        case CANCELLED -> "#7a7570";
                        case COMPLETED -> "#7a7570";
                    };
                    setStyle("-fx-text-fill: " + color + "; -fx-font-weight: 500;");
                }
            }
        });

        // cancel + delete buttons
        colResActions.setCellFactory(col -> new TableCell<>() {
            private final Button cancelBtn = new Button("Cancel");
            private final Button deleteBtn = new Button("✕");
            private final HBox   box       = new HBox(6, cancelBtn, deleteBtn);

            {
                cancelBtn.getStyleClass().add("btn-ghost");
                cancelBtn.setStyle("-fx-font-size: 10px; -fx-padding: 3 8 3 8;");
                deleteBtn.getStyleClass().addAll("btn-icon", "btn-icon-delete");
                box.setAlignment(Pos.CENTER_LEFT);

                cancelBtn.setOnAction(e -> {
                    ReservationDTO r = getTableView().getItems().get(getIndex());
                    if (r.status() != ReservationStatus.CANCELLED) {
                        reservationService.cancel(r.id());
                    }
                });

                deleteBtn.setOnAction(e -> {
                    ReservationDTO r = getTableView().getItems().get(getIndex());
                    onDeleteReservation(r);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void setupGuestTable() {
        colGuestName.setCellValueFactory(data-> new javafx.beans.property.SimpleStringProperty(data.getValue().name()));
        colGuestEmail.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().email()));
        colGuestPhone.setCellValueFactory(data->new javafx.beans.property.SimpleStringProperty(data.getValue().phone()));

        colGuestName.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                setStyle(empty ? "-fx-background-color: transparent;"
                        : "-fx-text-fill: #f0ece4; -fx-background-color: transparent;");

            }
        });
        colGuestEmail.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty){
                super.updateItem(item, empty);
                setText(empty || item==null?null:item);
                setStyle(empty ? "-fx-background-color: transparent;"
                        : "-fx-text-fill: #f0ece4; -fx-background-color: transparent;");

            }
        });
        colGuestPhone.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                setStyle(empty ? "-fx-background-color: transparent;"
                        : "-fx-text-fill: #7a7570; -fx-background-color: transparent;");
            }
        });
        colGuestAct.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(null));

        colGuestAct.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("✕");

            {
                deleteBtn.getStyleClass().addAll("btn-icon", "btn-icon-delete");
                deleteBtn.setOnAction(e -> {
                    int index = getIndex();
                    if (index < 0 || index >= getTableView().getItems().size()) return;
                    Guest guest = getTableView().getItems().get(index);
                    onDeleteGuest(guest);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setStyle("-fx-background-color: transparent;");
                setGraphic(empty ? null : deleteBtn);
            }
        });
        guestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        guestTable.setRowFactory(tv->{
            TableRow<Guest> row = new TableRow<>();
            row.selectedProperty().addListener((obs, was, isSelected)->{
                row.setStyle(isSelected
                        ? "-fx-background-color: rgba(201,168,76,0.08);"
                        : "-fx-background-color: #181818;");
            });
            return row;
        });


    }

    @FXML
    private void onAddGuest(){
        try{
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/guest_form.fxml")
            );

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Add guest");
            dialog.setScene(new Scene(loader.load()));
            dialog.setResizable(false);
            GuestController guestController = loader.getController();
            guestController.setGuestService(guestService);
            guestController.setStage(dialog);
            dialog.showAndWait();

        }
        catch (Exception e){
            logger.error("Something went wrong {}", e.getMessage());
        }
    }



    private void setupRoomTypeCombo() {
        roomTypeCombo.setItems(FXCollections.observableArrayList(
                "Deluxe", "Standard", "Suite", "Economy"
        ));
    }



    private void setupCalendar() {
        calendarGrid = new CalendarGridPane(YearMonth.now());


        monthLabel = new Label(calendarGrid.getMonthTitle());
        monthLabel.getStyleClass().add("calendar-title");

        // prev / next buttons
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


        reservationsPanel.getChildren().add(calendarCard);


        calendarGrid.setDayClickHandler(date -> {
            resFromDate.setValue(date);
            resToDate.setValue(date.plusDays(6));
            onFilterReservations();
            logger.info("Calendar day clicked: {}", date);
        });
    }


    @FXML private void onNavRooms()        { showPanel("rooms"); }
    @FXML private void onNavReservations() { showPanel("reservations"); }
    @FXML private void onNavGuests()       { showPanel("guests"); }

    private void showPanel(String panel) {

        setPanel(roomsPanel, false);
        setPanel(reservationsPanel, false);
        setPanel(guestsPanel, false);

        List.of(tabRooms, tabReservations, tabGuests,
                        navRooms, navReservations, navGuests)
                .forEach(b -> b.getStyleClass().remove("active"));

        switch (panel) {
            case "rooms" -> {
                setPanel(roomsPanel, true);
                tabRooms.getStyleClass().add("active");
                navRooms.getStyleClass().add("active");
            }
            case "reservations" -> {
                setPanel(reservationsPanel, true);
                tabReservations.getStyleClass().add("active");
                navReservations.getStyleClass().add("active");
            }
            case "guests" -> {
                setPanel(guestsPanel, true);
                tabGuests.getStyleClass().add("active");
                navGuests.getStyleClass().add("active");
            }
        }
    }

    private void setPanel(javafx.scene.Node panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }



    @FXML
    private void onShowAddRoom() {
        isEditMode   = false;
        selectedRoom = null;
        formTitle.setText("Add Room");
        saveRoomBtn.setText("Save");
        clearRoomForm();
        showFormPanel(true);
    }

    private void onEditRoom(Room room) {
        isEditMode   = true;
        selectedRoom = room;
        formTitle.setText("Edit Room  " + room.number());
        saveRoomBtn.setText("Update");
        roomNumberField.setText(room.number());
        roomTypeCombo.setValue(room.type());
        roomCapacityField.setText(String.valueOf(room.capacity()));
        roomPriceField.setText(String.valueOf(room.pricePerNight()));
        photosSelectedLabel.setText(room.photoList().size() + " existing photo(s)");
        showFormPanel(true);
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

    @FXML
    private void onSaveRoom() {
        String number   = roomNumberField.getText().trim();
        String type     = roomTypeCombo.getValue();
        String capStr   = roomCapacityField.getText().trim();
        String priceStr = roomPriceField.getText().trim();

        if (number.isEmpty() || type == null || capStr.isEmpty() || priceStr.isEmpty()) {
            showError("Validation", "All fields are required.");
            return;
        }

        try {
            int    capacity = Integer.parseInt(capStr);
            double price    = Double.parseDouble(priceStr);

            if (capacity <= 0 || price <= 0) {
                showError("Validation", "Capacity and price must be greater than zero.");
                return;
            }

            Room room = new Room(0, number, type, capacity, price, List.of());
            roomService.add(room, selectedPhotos);

            clearRoomForm();
            showFormPanel(false);

        } catch (NumberFormatException e) {
            showError("Validation", "Capacity must be a whole number, price must be a decimal.");
        }
    }

    @FXML
    private void onCancelForm() {
        clearRoomForm();
        showFormPanel(false);
    }

    @FXML
    private void onSelectPhotos() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Room Photos");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png")
        );
        List<File> files = chooser.showOpenMultipleDialog(
                selectPhotosBtn.getScene().getWindow()
        );
        if (files != null && !files.isEmpty()) {
            selectedPhotos = files;
            photosSelectedLabel.setText(files.size() + " photo(s) selected");
            logger.info("Selected {} photos", files.size());
        }
    }

    @FXML
    private void onRoomSearch() {
        String query = roomSearchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            roomTable.setItems(roomService.getRooms());
            return;
        }
        roomTable.setItems(
                roomService.getRooms().filtered(r ->
                        r.number().toLowerCase().contains(query) ||
                                r.type().toLowerCase().contains(query)
                )
        );
    }

    @FXML
    private void onRoomSelected() {
        selectedRoom = roomTable.getSelectionModel().getSelectedItem();
    }

    private void showFormPanel(boolean show) {
        roomFormPanel.setVisible(show);
        roomFormPanel.setManaged(show);
    }

    private void clearRoomForm() {
        roomNumberField.clear();
        roomTypeCombo.setValue(null);
        roomCapacityField.clear();
        roomPriceField.clear();
        selectedPhotos = new ArrayList<>();
        photosSelectedLabel.setText("No photos selected");
    }


    @FXML
    private void onNewReservation() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/reservation_form.fxml")
            );
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("New Reservation");
            dialog.setScene(new Scene(loader.load()));
            dialog.setResizable(false);

            ReservationController controller = loader.getController();
            controller.setReservationService(reservationService);
            controller.setRoomService(roomService);
            controller.setStage(dialog);

            dialog.showAndWait();
        } catch (Exception e) {
            logger.error("Failed to open reservation form", e);
        }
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

    private void onDeleteReservation(ReservationDTO reservation) {
        boolean confirmed = showConfirm(
                "Delete Reservation",
                "Delete reservation #" + reservation.id() + "?",
                "This action cannot be undone."
        );
        if (confirmed) {
            reservationService.remove(reservation);
        }
    }



    @FXML
    private void onDeleteGuest(Guest guest) {
        boolean confirmed = showConfirm(
                "Delete Guest",
                "Delete guest " + guest.name() + "?",
                "All reservation history will remain."
        );
        if (confirmed) {
            logger.info("Deleting guest {}", guest.id());
        }
    }


    private void updateStats() {
        if (roomService == null) return;
        Platform.runLater(() -> {
            int total = roomService.getRooms().size();
            statTotal.setText(String.valueOf(total));
            logger.debug("Stats updated: {} rooms", total);
        });
    }



    @FXML
    private void onLogout() {
        if (clockService != null) clockService.stop();
        if (authService  != null) authService.logout();

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/login.fxml")
            );
            Stage stage = (Stage) clockLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 800, 600));
            stage.setTitle("ReserveIt — Login");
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