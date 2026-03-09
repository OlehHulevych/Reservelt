package repository;

import Interfaces.IRoomReservation;
import model.Room;

import java.util.List;
import java.util.Optional;

public class RoomRepository implements IRoomReservation {
    @Override
    public void save(Room room) {

    }

    @Override
    public List<Room> findAll() {
        return List.of();
    }

    @Override
    public void delete(int id) {

    }

    @Override
    public Optional<Room> findById(int id) {
        return Optional.empty();
    }
}
