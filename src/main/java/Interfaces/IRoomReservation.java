package Interfaces;

import model.Room;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface IRoomReservation {
    public CompletableFuture<Boolean> save(Room room);
    public List<Room> findAll();
    public void delete(int id);
    public Optional<Room> findById(int id);
}
