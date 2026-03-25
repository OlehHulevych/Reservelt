package repository;

import Interfaces.IRoomReservation;
import jdk.jshell.spi.ExecutionControl;
import model.Room;
import model.RoomPhoto;
import util.DatabaseManager;
import util.PhotoService;

import javax.xml.crypto.Data;
import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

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
        return CompletableFuture.supplyAsync(()->{
            String sql = """
                SELECT r.Id AS room_id,
                    r.number AS room_number,
                    r.type AS room_type,
                    r.capacity AS room_capacity,
                    r.price AS room_price,
                    p.id AS photo_id,
                    p.path AS photo_path,
                    p.is_main AS photo_is_main
                FROM rooms r
                LEFT JOIN roomPhotos p ON p.room_id = r.id
                ORDER BY r.id    
                    """;
            try(PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sql)){
                ResultSet resultSet = stmt.executeQuery();
                Map<Integer, Room>  roomHashMap = new LinkedHashMap<Integer, Room>();
                Map<Integer, List<RoomPhoto>> photoHashMap = new LinkedHashMap<Integer, List<RoomPhoto>>();
                while(resultSet.next()){
                    int roomId = resultSet.getInt("room_id");
                    if(!roomHashMap.containsKey(roomId)){
                        roomHashMap.put(roomId, new Room(
                                roomId,
                                resultSet.getString("room_number"),
                                resultSet.getString("room_type"),
                                resultSet.getInt("room_capacity"),
                                resultSet.getDouble("room_price"),
                                new ArrayList<>()
                        ));
                        photoHashMap.put(roomId,new ArrayList<>());
                    }
                    int photoId = resultSet.getInt("photo_id");
                    if(!resultSet.wasNull()){
                        photoHashMap.get(roomId).add(new RoomPhoto(
                                photoId,
                                resultSet.getString("photo_path"),
                                roomId,
                                resultSet.getInt("photo_is_main") == 1
                        ));
                    }
                }
                return roomHashMap.values().stream().map(room -> new Room(
                        room.id(),
                        room.number(),
                        room.type(),
                        room.capacity(),
                        room.pricePerNight(),
                        photoHashMap.get(room.id())
                )).collect(Collectors.toList());

            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return null;
        },executor);
    }


    @Override
    public void delete(int id) throws ExecutionException, InterruptedException {
        if(id==0){
            System.err.println("The id of room is not found for deleting");
        }
        Optional<Room> room = findById(id).get();
        List<RoomPhoto> photoList = room.get().photoList();
        for(int i=0;i<photoList.size();i++){
            boolean result = _photoService.deletePhoto(photoList.get(i).id());
            if(!result){
                System.err.println("Failed to delete photo");
                return;
            }
        }
        String sql = "DELETE FROM rooms WHERE id = ?";
        try(PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sql)){
            stmt.setInt(1,id);
            int affectedRows = stmt.executeUpdate();
            if(affectedRows<1){
                System.err.println("Failed to delete room");
                return;
            }
        }
        catch (Exception e){
            System.err.println(e.getMessage());
        }
        System.out.println("Room was deleted successfully");

    }

    @Override
    public CompletableFuture<Optional<Room>> findById(int id) {
        return CompletableFuture.supplyAsync(()->{
            if (id <= 0) {
                return Optional.empty();
            }
            String sql = """
            
                SELECT r.Id AS room_id,
                r.number AS room_number,
                r.capacity AS room_capacity,
                r.type AS room_type,
                r.price AS room_price,
                p.Id AS photo_id,
                p.path AS photo_path,
                p.is_main AS photo_is_main
            FROM rooms r
            LEFT JOIN roomPhotos p ON p.room_id = r.id 
            WHERE r.Id = ?   
                """ ;
            try(PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sql))
            {
                stmt.setInt(1,id);
                ResultSet resultSet = stmt.executeQuery();

                Room room = null;
                List<RoomPhoto> roomPhotos = new ArrayList<>();
                while (resultSet.next()){
                    if(room==null){
                        room = new Room(resultSet.getInt("room_id"),
                                resultSet.getString("room_number"), resultSet.getString("room_type"),
                                resultSet.getInt("room_capacity"),
                                resultSet.getDouble("room_price"), new ArrayList<RoomPhoto>());
                    }
                    int photoId = resultSet.getInt("photo_id");
                    if(!resultSet.wasNull()){
                        roomPhotos.add(new RoomPhoto(
                                photoId,
                                resultSet.getString("photo_path"),
                                resultSet.getInt("room_id"),
                                resultSet.getInt("photo_is_main") == 1
                        ));
                    }
                }
                if(room==null){
                    return Optional.empty();
                }
                return Optional.of(new Room(room.id(), room.number(), room.type(), room.capacity(),room.pricePerNight(), roomPhotos));

            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
                    return Optional.empty();
                }
        );};




}
