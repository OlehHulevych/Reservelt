package Interfaces.Repositories;

import Requests.UpdatingRoomRequest;
import enums.RoomAvailability;
import model.Room;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public interface IRoomReservation {
    public CompletableFuture<Boolean> save(Room room, List<File> photos);
    public CompletableFuture<List<Room>> findAll();
    public void delete(int id) throws ExecutionException, InterruptedException;
    public CompletableFuture<Optional<Room>> findById(int id);
    public CompletableFuture<Long> findByAvailability(RoomAvailability availability);
    public CompletableFuture<Void> updateRoom(UpdatingRoomRequest request);

}
