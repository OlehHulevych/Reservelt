package service;

import Requests.UpdatingRoomRequest;
import enums.RoomAvailability;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.RoomRepository;

import java.io.File;
import java.util.List;
import java.util.concurrent.CompletableFuture;


public class RoomService {
    private static final Logger logger =  LoggerFactory.getLogger(RoomService.class);
    private final ObservableList<Room> rooms = FXCollections.observableArrayList();

    public final RoomRepository roomRepository;
    public ReservationService _reservationService;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public void setReservationService(ReservationService reservationService){
        _reservationService = reservationService;
    }


    public void loadAll(){
        roomRepository.findAll().thenAccept(list->Platform.runLater(()->{
            rooms.setAll(list);
            logger.info("Loaded {} rooms ", list.size());
        }))
                .exceptionally(e->{
                    logger.error("Failed to load rooms", e);
                    return null;
                });
    }

    public void add(Room room, List<File> photos ){
        if(room==null){
            logger.warn("There is no data for adding room ");
            return;
        }
        roomRepository.save(room,photos).thenAccept(success-> Platform.runLater(()->{
            if(success){
                loadAll();
                logger.info("Loaded {} added", room.number() );
            }
            else{
                logger.warn("Failed to add room {}", room.number());
            }
        })).exceptionally((e)->{
            logger.error("Unexpected error adding room {} ", room.number(), e);
            return null;
        });

    }
    public boolean remove(Room room) {
        if(room==null){
            logger.warn("There is no room for deletion");
            return false;
        }
        try{ roomRepository.delete(room.id());
            Platform.runLater(()->{
                rooms.remove(room);
                _reservationService.loadAll();
                loadAll();
                logger.info("The room {} was deleted",room.number());

            });
            return true;}
       catch (Exception e){
            logger.error("Failed to delete room {}",e.getMessage());
            return false;
       }
    }

    public void update(UpdatingRoomRequest request){
        if(request==null || request.roomId()<0){
            logger.warn("Required data is missing");
        }
        roomRepository.updateRoom(request).thenRun(() -> Platform.runLater(this::loadAll));
    }

    public void findById(int id){
        if(id<0){
            logger.warn("There is no id for finding room");
        }
        roomRepository.findById(id).thenAccept(optional->Platform.runLater(()->{
            if(optional.isPresent()){
                logger.info("Found room {} ", optional.get().number());
            }
            else{
                logger.warn("Room with id {} is not found" ,id);
            }
        })).exceptionally(e->{
            logger.warn("Failed to find room {}",id,e);
            return null;
        });
    }

    public CompletableFuture<Long> findByAvailability(RoomAvailability availability){
        return roomRepository.findByAvailability(availability);
    }

    public boolean exists(String number){
        return rooms.stream().anyMatch(r->r.number().equalsIgnoreCase(number));
    }
    public ObservableList<Room> getRooms(){
        return rooms;
    }
}
