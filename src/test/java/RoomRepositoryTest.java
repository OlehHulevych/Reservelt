import model.Room;
import org.junit.jupiter.api.*;
import repository.RoomRepository;
import util.DatabaseManager;

import java.sql.Connection;
import static org.junit.jupiter.api.Assertions.*;

public class RoomRepositoryTest {

    private static Connection connection;
    private RoomRepository roomRepository;

    @BeforeAll
    static void setUpDb() throws Exception {
        connection = DatabaseManager.getConnection();
    }

    @BeforeEach
    void setUp() throws Exception {
        roomRepository = new RoomRepository(connection);
    }

    @AfterAll
    static void closeDb() throws Exception {
        if (connection != null) connection.close();
    }

    @Test
    void save_shouldReturnTrue_whenRoomIsValid() {
        Room room = new Room(0,"101", "Deluxe", 2, 400);
        Boolean result = roomRepository.save(room).join();
        assertTrue(result);
    }
}