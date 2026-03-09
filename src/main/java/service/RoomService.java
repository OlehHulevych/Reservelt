package service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Room;
import org.slf4j.LoggerFactory;
import repository.RoomRepository;

import java.util.logging.Logger;

public class RoomService {
    private static final Logger logger = (Logger) LoggerFactory.getLogger(RoomService.class);

    private final ObservableList<Room> Rooms = FXCollections.observableArrayList();
    public final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public void add(){

    }
    public boolean remove(){
        return false;
    }
    public ObservableList<Room> getRooms(){
        return Rooms;
    }
}
