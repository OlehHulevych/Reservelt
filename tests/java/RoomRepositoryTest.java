import model.Room;
import model.RoomPhoto;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import repository.RoomRepository;
import util.HibernateUtil;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RoomRepositoryTest {

    private static RoomRepository roomRepository;


    @BeforeAll
    static void setup() throws SQLException {
        HibernateUtil.getSessionFactory();
        roomRepository = new RoomRepository();
    }

    @BeforeEach
    void cleanup() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.createMutationQuery("DELETE FROM RoomPhoto").executeUpdate();
            session.createMutationQuery("DELETE FROM Room").executeUpdate();
            tx.commit();
        }
    }

    @AfterAll
    static void teardown() {
        HibernateUtil.shutdown();
    }

    // ── helper ─────────────────────────────────────────────────

    private Room buildRoom(String number) {
        return new Room(0, number, "Deluxe", 2, 150.0, List.of());
    }

    private Room buildRoom(String number, String type, int capacity, double price) {
        return new Room(0, number, type, capacity, price, List.of());
    }



    @Test
    void save_shouldReturnTrue_whenRoomIsValid() throws Exception {
        boolean result = roomRepository.save(buildRoom("101"), List.of()).get();
        assertTrue(result);
    }

    @Test
    @DisplayName("persists room to database")
    void save_shouldPersistRoom_whenValid() throws Exception {
        roomRepository.save(buildRoom("102"), List.of()).get();

        List<Room> all = roomRepository.findAll().get();
        assertEquals(1, all.size());
        assertEquals("102", all.get(0).number());
    }

    @Test
    @DisplayName("returns false when room is null")
    void save_shouldReturnFalse_whenRoomIsNull() throws Exception {
        boolean result = roomRepository.save(null, List.of()).get();
        assertFalse(result);
    }

    @Test
    @DisplayName("persists all fields correctly")
    void save_shouldPersistCorrectFields() throws Exception {
        Room room = buildRoom("201", "Suite", 4, 350.0);
        roomRepository.save(room, List.of()).get();

        List<Room> all = roomRepository.findAll().get();
        Room saved = all.get(0);

        assertAll(
                () -> assertEquals("201",   saved.number()),
                () -> assertEquals("Suite", saved.type()),
                () -> assertEquals(4,       saved.capacity()),
                () -> assertEquals(350.0,   saved.pricePerNight())
        );
    }

    @Test
    @DisplayName("persists multiple rooms")
    void save_shouldPersistMultipleRooms() throws Exception {
        roomRepository.save(buildRoom("101"), List.of()).get();
        roomRepository.save(buildRoom("102"), List.of()).get();
        roomRepository.save(buildRoom("103"), List.of()).get();

        assertEquals(3, roomRepository.findAll().get().size());
    }

    @Test
    @DisplayName("saves photos when provided")
    void save_shouldSavePhotos_whenPhotosProvided() throws Exception {
        File photo = new File("tests/resources/test_image_1.jpg");
        assumeTrue(photo.exists(), "Test image missing — skipping");

        roomRepository.save(buildRoom("301"), List.of(photo)).get();

        List<Room> all = roomRepository.findAll().get();
        assertFalse(all.get(0).photoList().isEmpty());
    }

    @Test
    @DisplayName("marks first photo as main")
    void save_shouldMarkFirstPhoto_asMain() throws Exception {
        File photo1 = new File("tests/resources/test_image_1.jpg");
        File photo2 = new File("tests/resources/test_image_2.jpg");
        assumeTrue(photo1.exists() && photo2.exists(), "Test images missing — skipping");

        roomRepository.save(buildRoom("302"), List.of(photo1, photo2)).get();

        List<RoomPhoto> photos = roomRepository.findAll().get().get(0).photoList();
        long mainCount = photos.stream().filter(RoomPhoto::isMain).count();
        assertEquals(1, mainCount);
        assertTrue(photos.stream().anyMatch(RoomPhoto::isMain));
    }

    @Test
    void save_shouldGenerateId() throws Exception {
        roomRepository.save(buildRoom("401"), List.of()).get();

        Room saved = roomRepository.findAll().get().get(0);
        assertTrue(saved.id() > 0);
    }



    @Test
    @DisplayName("returns empty list when no rooms exist")
    void findAll_shouldReturnEmptyList_whenNoRooms() throws Exception {
        List<Room> result = roomRepository.findAll().get();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("returns all saved rooms")
    void findAll_shouldReturnAllRooms() throws Exception {
        roomRepository.save(buildRoom("101"), List.of()).get();
        roomRepository.save(buildRoom("102"), List.of()).get();

        assertEquals(2, roomRepository.findAll().get().size());
    }

    @Test
    @DisplayName("returns rooms with their photos")
    void findAll_shouldReturnRoomsWithPhotos() throws Exception {
        File photo = new File("tests/resources/test_image_1.jpg");
        assumeTrue(photo.exists(), "Test image missing — skipping");

        roomRepository.save(buildRoom("501"), List.of(photo)).get();

        List<Room> result = roomRepository.findAll().get();
        assertFalse(result.get(0).photoList().isEmpty());
    }

    @Test
    void findAll_shouldReturnEmptyPhotoList_whenNoPhotos() throws Exception {
        roomRepository.save(buildRoom("601"), List.of()).get();

        List<Room> result = roomRepository.findAll().get();
        assertNotNull(result.get(0).photoList());
        assertTrue(result.get(0).photoList().isEmpty());
    }

    @Test
    void findAll_shouldReturnCorrectNumbers() throws Exception {
        roomRepository.save(buildRoom("701"), List.of()).get();
        roomRepository.save(buildRoom("702"), List.of()).get();

        List<String> numbers = roomRepository.findAll().get()
                .stream()
                .map(Room::number)
                .toList();

        assertTrue(numbers.contains("701"));
        assertTrue(numbers.contains("702"));
    }




    @Test
    void findById_shouldReturnRoom_whenExists() throws Exception {
        roomRepository.save(buildRoom("801"), List.of()).get();
        int id = roomRepository.findAll().get().get(0).id();

        Optional<Room> result = roomRepository.findById(id).get();
        assertTrue(result.isPresent());
        assertEquals("801", result.get().number());
    }

    @Test
    void findById_shouldReturnEmpty_whenNotFound() throws Exception {
        Optional<Room> result = roomRepository.findById(99999).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_shouldReturnEmpty_whenIdIsZero() throws Exception {
        Optional<Room> result = roomRepository.findById(0).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_shouldReturnEmpty_whenIdIsNegative() throws Exception {
        Optional<Room> result = roomRepository.findById(-1).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_shouldReturnCorrectRoom_whenMultipleExist() throws Exception {
        roomRepository.save(buildRoom("901"), List.of()).get();
        roomRepository.save(buildRoom("902"), List.of()).get();

        List<Room> all = roomRepository.findAll().get();
        int targetId = all.get(1).id();

        Optional<Room> result = roomRepository.findById(targetId).get();
        assertTrue(result.isPresent());
        assertEquals("902", result.get().number());
    }

    @Test
    void findById_shouldReturnCorrectFields() throws Exception {
        roomRepository.save(buildRoom("1001", "Suite", 4, 500.0), List.of()).get();
        int id = roomRepository.findAll().get().get(0).id();

        Room room = roomRepository.findById(id).get().orElseThrow();

        assertAll(
                () -> assertEquals("1001",  room.number()),
                () -> assertEquals("Suite", room.type()),
                () -> assertEquals(4,       room.capacity()),
                () -> assertEquals(500.0,   room.pricePerNight())
        );
    }


    @Test
    void delete_shouldRemoveRoom_whenExists() throws Exception {
        roomRepository.save(buildRoom("1101"), List.of()).get();
        int id = roomRepository.findAll().get().get(0).id();

        roomRepository.delete(id);

        assertTrue(roomRepository.findAll().get().isEmpty());
    }

    @Test
    void delete_shouldNotThrow_whenRoomNotFound() {
        assertDoesNotThrow(() -> roomRepository.delete(99999));
    }

    @Test
    void delete_shouldNotThrow_whenIdIsZero() {
        assertDoesNotThrow(() -> roomRepository.delete(0));
    }

    @Test
    void delete_shouldNotDeleteOtherRooms() throws Exception {
        roomRepository.save(buildRoom("1201"), List.of()).get();
        roomRepository.save(buildRoom("1202"), List.of()).get();

        List<Room> all = roomRepository.findAll().get();
        int idToDelete = all.get(0).id();

        roomRepository.delete(idToDelete);

        List<Room> remaining = roomRepository.findAll().get();
        assertEquals(1, remaining.size());
        assertEquals("1202", remaining.get(0).number());
    }

    @Test
    void delete_shouldCascadeDeletePhotos() throws Exception {
        File photo = new File("tests/resources/test_image_1.jpg");
        assumeTrue(photo.exists(), "Test image missing — skipping");

        roomRepository.save(buildRoom("1301"), List.of(photo)).get();
        int id = roomRepository.findAll().get().get(0).id();

        roomRepository.delete(id);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<RoomPhoto> photos = session
                    .createQuery(
                            "FROM RoomPhoto p WHERE p.room.id = :id",
                            RoomPhoto.class)
                    .setParameter("id", id)
                    .getResultList();
            assertTrue(photos.isEmpty());
        }
    }

    @Test
    void delete_shouldMakeRoomUnfindable() throws Exception {
        roomRepository.save(buildRoom("1401"), List.of()).get();
        int id = roomRepository.findAll().get().get(0).id();

        roomRepository.delete(id);

        Optional<Room> result = roomRepository.findById(id).get();
        assertTrue(result.isEmpty());
    }

}