package repository;

import Requests.UpdatingRoomRequest;
import enums.RoomAvailability;
import model.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import util.HibernateUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RoomRepositoryTest {

    private static RoomRepository roomRepository;

    @BeforeAll
    static void setUpRepository() throws SQLException {
        roomRepository = new RoomRepository();
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @BeforeEach
    void cleanDatabase() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.createMutationQuery("DELETE FROM Reservation").executeUpdate();
            session.createMutationQuery("DELETE FROM RoomPhoto").executeUpdate();
            session.createMutationQuery("DELETE FROM Room").executeUpdate();
            session.createMutationQuery("DELETE FROM Guest").executeUpdate();
            tx.commit();
        }
    }


    @Test
    @Order(1)
    void save_nullRoom_returnsFalse() throws Exception {
        boolean result = roomRepository.save(null, List.of()).get();
        assertFalse(result);
    }


    @Test
    @Order(2)
    void save_validRoomWithNoPhotos_returnsTrueAndRoomIsPersisted() throws Exception {
        Room room = buildRoom("101");

        boolean saved = roomRepository.save(room, List.of()).get();

        assertTrue(saved);
        Optional<Room> found = roomRepository.findById(room.id()).get();
        assertTrue(found.isPresent());
        assertEquals("101", found.get().number());
    }


    @Test
    @Order(3)
    void findAll_afterSavingTwoRooms_returnsBothRooms() throws Exception {
        roomRepository.save(buildRoom("201"), List.of()).get();
        roomRepository.save(buildRoom("202"), List.of()).get();

        List<Room> rooms = roomRepository.findAll().get();

        assertEquals(2, rooms.size());
    }


    @Test
    @Order(4)
    void delete_existingRoom_isRemovedFromDatabase() throws Exception {
        Room room = buildRoom("301");
        roomRepository.save(room, List.of()).get();
        int savedId = room.id();

        assertDoesNotThrow(() -> roomRepository.delete(savedId));

        Optional<Room> afterDelete = roomRepository.findById(savedId).get();
        assertFalse(afterDelete.isPresent());
    }


    @Test
    @Order(5)
    void delete_nonExistingRoom_doesNotThrow() {
        assertDoesNotThrow(() -> roomRepository.delete(Integer.MAX_VALUE));
    }


    @Test
    @Order(6)
    void findById_nonPositiveId_returnsEmpty() throws Exception {
        assertTrue(roomRepository.findById(0).get().isEmpty());
        assertTrue(roomRepository.findById(-5).get().isEmpty());
    }


    @Test
    @Order(7)
    void findByAvailability_andUpdateRoom_coverRemainingBranches() throws Exception {
        Room room = buildRoom("401");
        roomRepository.save(room, List.of()).get();

        assertEquals(1L, roomRepository.findByAvailability(RoomAvailability.FREE).get());
        assertEquals(0L, roomRepository.findByAvailability(RoomAvailability.OCCUPIED).get());

        persistActiveReservation(room.id());

        assertEquals(0L, roomRepository.findByAvailability(RoomAvailability.FREE).get());
        assertEquals(1L, roomRepository.findByAvailability(RoomAvailability.OCCUPIED).get());

        assertDoesNotThrow(() -> roomRepository.updateRoom(null).get());
        UpdatingRoomRequest validReq = new UpdatingRoomRequest(
                "401-B", "SUITE", List.of(), 250.0, 4, room.id()
        );
        roomRepository.updateRoom(validReq).get();

        Optional<Room> updated = roomRepository.findById(room.id()).get();
        assertTrue(updated.isPresent());
        assertEquals(250.0, updated.get().pricePerNight(), 0.001);
        assertEquals(4, updated.get().capacity());
        assertEquals("401-B", updated.get().number());
    }
    @Test
    @Order(8)
    void updateRoom_withZeroAndNullFields_leavesRoomUnchanged() throws Exception {
        Room room = buildRoom("501");
        roomRepository.save(room, List.of()).get();

        UpdatingRoomRequest req = new UpdatingRoomRequest(null, null, List.of(), 0, 0, room.id());
        roomRepository.updateRoom(req).get();

        Optional<Room> result = roomRepository.findById(room.id()).get();
        assertTrue(result.isPresent());
        assertEquals("501", result.get().number());
        assertEquals(100.0, result.get().pricePerNight(), 0.001);
    }


    private void persistActiveReservation(int roomId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Guest guest = new Guest();
            guest.setName("Test Guest");
            guest.setEmail("guest@test.hotel");
            guest.setPhone("000-000-0000");
            session.persist(guest);
            session.flush();

            Room managed = session.get(Room.class, roomId);
            Reservation reservation = new Reservation();
            reservation.setRoom(managed);
            reservation.setGuest(guest);
            reservation.setCheckIn(LocalDate.now());
            reservation.setCheckOut(LocalDate.now().plusDays(1));
            reservation.setStatus(ReservationStatus.CONFIRMED);
            session.persist(reservation);

            tx.commit();
        }
    }

    private Room buildRoom(String number) {
        Room room = new Room();
        room.setNumber(number);
        room.setCapacity(2);
        room.setPrice(100.0);
        room.setType("STANDARD");
        return room;
    }

}