package ui;

import Requests.UpdatingRoomRequest;
import enums.RoomAvailability;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.RoomService;
import util.TableFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class RoomController {

    private static final Logger logger = LoggerFactory.getLogger(RoomController.class);

    private RoomService roomService;

    @FXML private Label  statTotal;
    @FXML private Label  statAvailable;
    @FXML private Label  statOccupied;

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

    private List<File> selectedPhotos = new ArrayList<>();
    private Room       selectedRoom   = null;
    private boolean    isEditMode     = false;

    @FXML
    public void initialize() {
        setupRoomTable();
        setupRoomTypeCombo();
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

    private void setupRoomTable() {
        colRoomNumber.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().number()));
        colRoomType.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().type()));
        colRoomCap.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().capacity()));
        colRoomPrice.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().pricePerNight()));
        colRoomPhotos.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(data.getValue().photoList().size()));

        colRoomActions.setCellFactory(col -> TableFactory.actionCell(
                (room, index) -> onEditRoom(room),
                (room, index) -> onDeleteRoom(room)
        ));

        roomTable.setRowFactory(tv -> TableFactory.darkRow());
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void setupRoomTypeCombo() {
        roomTypeCombo.setItems(FXCollections.observableArrayList(
                "Deluxe", "Standard", "Suite", "Economy"
        ));
    }

    private void updateStats() {
        if (roomService == null) return;
        Platform.runLater(() -> {
            statTotal.setText(String.valueOf(roomService.getRooms().size()));
            roomService.findByAvailability(RoomAvailability.FREE)
                    .thenAccept(count -> Platform.runLater(() ->
                            statAvailable.setText(String.valueOf(count))));
            roomService.findByAvailability(RoomAvailability.OCCUPIED)
                    .thenAccept(count -> Platform.runLater(() ->
                            statOccupied.setText(String.valueOf(count))));
        });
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
        if (confirmed) roomService.remove(room);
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

            if (isEditMode) {
                UpdatingRoomRequest request = new UpdatingRoomRequest(
                        number, type, selectedPhotos, price, capacity, selectedRoom.id());
                roomService.update(request);
            } else {
                roomService.add(new Room(0, number, type, capacity, price, List.of()), selectedPhotos);
            }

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
        roomTable.setItems(roomService.getRooms().filtered(r ->
                r.number().toLowerCase().contains(query) ||
                        r.type().toLowerCase().contains(query)
        ));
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