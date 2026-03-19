
import model.Room;
import model.RoomPhoto;
import org.junit.jupiter.api.*;
import repository.RoomRepository;
import util.DatabaseManager;

import javax.swing.text.html.Option;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

public class RoomRepositoryTest {

    private static Connection connection;
    private RoomRepository roomRepository;

    private File getPhoto(String filename){
        URL resource = getClass().getResource("/" + filename);
        assertNotNull(resource, "Photo not found: " + filename
                + " — check it exists in src/test/resources");
        return new File(resource.getFile());
    }
    @BeforeAll
    static void setUpDb() throws Exception {
        connection = DatabaseManager.getConnection();

    }

    @BeforeEach
    void setUp() throws Exception {
        roomRepository = new RoomRepository();
        connection.createStatement().executeUpdate("DELETE FROM roomPhotos");
        connection.createStatement().executeUpdate("DELETE FROM rooms");
        connection.createStatement().executeUpdate("DELETE FROM sqlite_sequence WHERE name='rooms'");
        connection.createStatement().executeUpdate("DELETE FROM sqlite_sequence WHERE name='roomPhotos'");
    }

    @AfterAll
    static void closeDb() throws Exception {
        if (connection != null) connection.close();
    }

    @Test
    void save_shouldReturnTrue_whenRoomIsValid() {
        File photo1 = getPhoto("resources/test_image_1.jpg");
        File photo2 = getPhoto("resources/test_image_2.jpg");
        Room room = new Room(0,"101", "Deluxe", 2, 400 , new ArrayList<RoomPhoto>());
        Boolean result = roomRepository.save(room, List.of(photo1, photo2)).join();
        assertTrue(result);
    }
    @Test
    void findAll_shouldReturnEmptyList_whenNoRoomsExist() throws Exception {
        List<Room> result = roomRepository.findAll().get();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_shouldReturnAllRooms() throws Exception {
        roomRepository.save(new Room(0, "101", "Single", 1, 200, new ArrayList<>()), List.of()).join();
        roomRepository.save(new Room(0, "102", "Double", 2, 400, new ArrayList<>()), List.of()).join();
        roomRepository.save(new Room(0, "103", "Suite",  4, 800, new ArrayList<>()), List.of()).join();

        List<Room> result = roomRepository.findAll().get();

        assertEquals(3,     result.size());
        assertEquals("101", result.get(0).number());
        assertEquals("102", result.get(1).number());
        assertEquals("103", result.get(2).number());
    }

    @Test
    void findAll_shouldReturnRoomsWithCorrectData() throws Exception {
        roomRepository.save(new Room(0, "101", "Deluxe", 2, 400, new ArrayList<>()), List.of()).join();

        List<Room> result = roomRepository.findAll().get();

        assertEquals(1,        result.size());
        assertEquals("101",    result.get(0).number());
        assertEquals("Deluxe", result.get(0).type());
        assertEquals(2,        result.get(0).capacity());
        assertEquals(400,      result.get(0).pricePerNight());
    }

    @Test
    void findAll_shouldReturnRoomsWithPhotos() throws Exception {
        roomRepository.save(new Room(0, "101", "Deluxe", 2, 400, new ArrayList<>()),
                List.of(getPhoto("test_image_1.jpg"), getPhoto("test_image_2.jpg"))
        ).join();

        List<Room> result = roomRepository.findAll().get();

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).photoList().size());
        assertTrue(result.get(0).photoList().get(0).is_main());
        assertFalse(result.get(0).photoList().get(1).is_main());
    }

    @Test
    void findAll_shouldReturnEmptyPhotoList_whenRoomHasNoPhotos() throws Exception {
        roomRepository.save(new Room(0, "101", "Single", 1, 200, new ArrayList<>()), List.of()).join();

        List<Room> result = roomRepository.findAll().get();

        assertEquals(1, result.size());
        assertNotNull(result.get(0).photoList());
        assertTrue(result.get(0).photoList().isEmpty());
    }

    @Test
    void findAll_shouldKeepPhotosLinkedToCorrectRoom() throws Exception {
        roomRepository.save(new Room(0, "101", "Single", 1, 200, new ArrayList<>()),
                List.of(getPhoto("test_image_1.jpg"))
        ).join();
        roomRepository.save(new Room(0, "102", "Double", 2, 400, new ArrayList<>()),
                List.of(getPhoto("test_image_1.jpg"), getPhoto("test_image_2.jpg"))
        ).join();

        List<Room> result = roomRepository.findAll().get();

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).photoList().size());
        assertEquals(2, result.get(1).photoList().size());
    }

    @Test
    public void findById_shouldReturnRoom_whenRoomExists() throws ExecutionException, InterruptedException {
        roomRepository.save(new Room(0, "101",
                "Deluxe",2,400, new ArrayList<>()),List.of()).join();
        int realId = roomRepository.findAll().get().get(0).id();
        Optional<Room> room = roomRepository.findById(realId).get();
        assertTrue(room.isPresent());
        assertEquals("101", room.get().number());
        assertEquals("Deluxe", room.get().type());
        assertEquals(2, room.get().capacity());
        assertEquals(400, room.get().pricePerNight());
    }

    @Test
    public void findById_shouldReturnRoomWithPhotos_whenRoomHasPhoto() throws ExecutionException, InterruptedException {
        roomRepository.save(new Room(0, "101", "Deluxe", 2,400, new ArrayList<>()),
                List.of(getPhoto("test_image_1.jpg"),getPhoto("test_image_2.jpg"))).join();
        int realId = roomRepository.findAll().get().get(0).id();
        Optional<Room> room = roomRepository.findById(realId).get();

        assertTrue(room.isPresent());
        assertEquals(2, room.get().photoList().size());
    }
    @Test
    public void findById_shouldReturnCorrectRooms_whenMultipleRoomsExist() throws ExecutionException, InterruptedException {
        roomRepository.save(new Room(0, "101", "Deluxe", 2, 400, new ArrayList<>()), List.of()).join();
        roomRepository.save(new Room(0, "102", "King", 2, 200, new ArrayList<>()), List.of()).join();
        int roomId1 = roomRepository.findAll().get().get(0).id();
        int roomId2 = roomRepository.findAll().get().get(1).id();

        Optional<Room> room1 = roomRepository.findById(roomId1).get();
        Optional<Room> room2 = roomRepository.findById(roomId2).get();

        assertTrue(room1.isPresent());
        assertTrue(room2.isPresent());
        assertEquals("101", room1.get().number());
        assertEquals("102", room2.get().number());
    }
    @Test
    public void delete_shouldDeleteRoom_whenRoomExistsWithoutPhotos() throws Exception {
        roomRepository.save(new Room(0, "101", "Single", 1, 200, new ArrayList<RoomPhoto>()), List.of()).join();
        int realId = roomRepository.findAll().get().get(0).id();

        roomRepository.delete(realId);

        Optional<Room> result = roomRepository.findById(realId).get();
        assertFalse(result.isPresent());
    }
    @Test
    void delete_shouldDeleteRoomAndPhotos_whenRoomHasPhotos() throws Exception {
        roomRepository.save(new Room(0, "101", "Deluxe", 2, 400, new ArrayList<>()),
                List.of(getPhoto("test_image_1.jpg"), getPhoto("test_image_2.jpg"))
        ).join();

        int realId = roomRepository.findAll().get().get(0).id();

        roomRepository.delete(realId);

        Optional<Room> result = roomRepository.findById(realId).get();
        assertFalse(result.isPresent());

        List<Room> allRooms = roomRepository.findAll().get();
        assertTrue(allRooms.isEmpty());
    }


}