package Interfaces;

import model.Room;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface IRoomReservation {
    public CompletableFuture<Boolean> save(Room room, List<File> photos);
    public CompletableFuture<List<Room>> findAll();
    public void delete(int id);
    public CompletableFuture<Optional<Room>> findById(int id);
}
