package repository;

import Interfaces.IRoomReservation;
import jdk.jshell.spi.ExecutionControl;
import model.Room;
import util.DatabaseManager;
import util.PhotoService;

import java.io.File;
import java.sql.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoomRepository implements IRoomReservation {
    private final Connection _connection;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final PhotoService _photoService;

    public RoomRepository() throws SQLException {
        _photoService = new PhotoService();
        _connection = DatabaseManager.getConnection();

    }
    @Override
    public CompletableFuture<Boolean> save(Room room, List<File> photos) {
        return CompletableFuture.supplyAsync(()-> {
            try {
                if (room == null) {
                    System.out.println("There is no data for creating room, please try later");
                    return false;
                }
                String sqlRow = "INSERT INTO rooms(number, type, capacity, price) VALUES(?,?,?,?)";
                PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sqlRow, Statement.RETURN_GENERATED_KEYS);
                stmt.setString(1, room.number());
                stmt.setString(2, room.type());
                stmt.setInt(3, room.capacity());
                stmt.setDouble(4, room.pricePerNight());
                stmt.executeUpdate();
                ResultSet keys = stmt.getGeneratedKeys();
                int generatedId = keys.getInt(1);
                if(generatedId==0){
                    return false;
                }
                boolean photosResult = _photoService.savePhotos(photos, generatedId);
                if(!photosResult){
                    return false;
                }


            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
            return true;
        }, executor);



    }

    @Override
    public CompletableFuture<List<Room>> findAll() {
        return null;
    }


    @Override
    public void delete(int id) {

    }

    @Override
    public Optional<Room> findById(int id) {
        return Optional.empty();
    }
}
