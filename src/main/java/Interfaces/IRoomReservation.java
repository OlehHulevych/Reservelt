package Interfaces;

import model.Room;

import java.util.List;
import java.util.Optional;

public interface IRoomReservation {
    public void save(Room room);
    public List<Room> findAll();
    public void delete(int id);
    public Optional<Room> findById(int id);
}
