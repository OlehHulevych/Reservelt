import model.Room;
import org.junit.jupiter.api.*;
import repository.RoomRepository;
import util.DatabaseManager;

import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.util.List;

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
    }

    @AfterAll
    static void closeDb() throws Exception {
        if (connection != null) connection.close();
    }

    @Test
    void save_shouldReturnTrue_whenRoomIsValid() {
        File photo1 = getPhoto("resources/test_image_1.jpg");
        File photo2 = getPhoto("resources/test_image_2.jpg");
        Room room = new Room(0,"101", "Deluxe", 2, 400);
        Boolean result = roomRepository.save(room, List.of(photo1, photo2)).join();
        assertTrue(result);
    }
}