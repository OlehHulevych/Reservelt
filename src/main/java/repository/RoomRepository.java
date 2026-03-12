package repository;

import Interfaces.IRoomReservation;
import model.Room;
import util.DatabaseManager;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class RoomRepository implements IRoomReservation {
    private final Connection _connection;
    public RoomRepository(Connection connection) {
        _connection = connection;
    }

    public RoomRepository() throws SQLException {
        _connection = DatabaseManager.getConnection();
    }
    @Override
    public CompletableFuture<Boolean> save(Room room) {
        return CompletableFuture.supplyAsync(()-> {
            try {
                if (room == null) {
                    System.out.println("There is no data for creating room, please try later");
                    return false;
                }

                Statement statement = _connection.createStatement();

                String sqlRow = String.format(
                        "INSERT INTO rooms(number, type, capacity, price) VALUES(%s, '%s', '%s', %.2f)",
                        room.number(), room.type(), room.capacity(), room.pricePerNight()
                );                int result = statement.executeUpdate(sqlRow);

                return result > 0;

            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
            return false;
        });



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
