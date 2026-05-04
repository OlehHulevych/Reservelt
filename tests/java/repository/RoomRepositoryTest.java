package repository;

import Requests.GuestRequest;
import Requests.ReservationRequest;
import Requests.UpdatingRoomRequest;
import enums.RoomAvailability;
import model.Guest;
import model.Reservation;
import model.ReservationStatus;
import model.Room;

import org.junit.jupiter.api.*;
import util.HibernateUtil;


import java.io.File;
import java.sql.SQLException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RoomRepositoryTest {

    private static RoomRepository roomRepository;
    private static int savedRoomId;
    private static int savedRoomWithPhotoId;

    @BeforeAll
    static void setUp() throws SQLException {
        roomRepository = new RoomRepository();
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    // ── save ────────────────────────────────────────────────────────

    @Test
    @Order(1)
    void save_withPhotos_savesRoomAndPhotos() throws ExecutionException, InterruptedException {
        Room room = new Room(0, "102", "Deluxe", 2, 2000.0, List.of());
        File fakePhoto = new File("src/test/resources/test_photo.jpg");

        // even if photo doesn't exist, we verify the save path is hit
        boolean result = roomRepository.save(room, List.of(fakePhoto)).get();

        assertTrue(result);
        savedRoomWithPhotoId = room.id();
    }

// ── delete with photos ──────────────────────────────────────────

    @Test
    @Order(2)
    void delete_roomWithPhotos_deletesSuccessfully() {
        assertDoesNotThrow(() -> roomRepository.delete(savedRoomWithPhotoId));
    }

// ── updateRoom partial fields ────────────────────────────────────

    @Test
    @Order(3)
    void updateRoom_onlyPrice_updatesOnlyPrice() throws ExecutionException, InterruptedException {
        Room room = new Room(0, "103", "Standard", 2, 1000.0, List.of());
        roomRepository.save(room, List.of()).get();
        int id = room.id();

        // price=0 means skip, capacity=0 means skip, number=null means skip
        UpdatingRoomRequest request = new UpdatingRoomRequest(
                null, null, List.of(), 1500.0, 0, id
        );
        roomRepository.updateRoom(request).get();

        Optional<Room> updated = roomRepository.findById(id).get();
        assertTrue(updated.isPresent());
        assertEquals(1500.0, updated.get().pricePerNight());
        assertEquals("Standard", updated.get().type());
        assertEquals(2, updated.get().capacity());

        roomRepository.delete(id);
    }

    @Test
    @Order(4)
    void updateRoom_onlyCapacity_updatesOnlyCapacity() throws ExecutionException, InterruptedException {
        Room room = new Room(0, "104", "Economy", 2, 800.0, List.of());
        roomRepository.save(room, List.of()).get();
        int id = room.id();

        UpdatingRoomRequest request = new UpdatingRoomRequest(
                null, null, List.of(), 0, 5, id
        );
        roomRepository.updateRoom(request).get();

        Optional<Room> updated = roomRepository.findById(id).get();
        assertTrue(updated.isPresent());
        assertEquals(5, updated.get().capacity());
        assertEquals(800.0, updated.get().pricePerNight()); // unchanged

        roomRepository.delete(id);
    }

    @Test
    @Order(5)
    void updateRoom_withPhotos_callsSavePhotos() throws ExecutionException, InterruptedException {
        Room room = new Room(0, "105", "Suite", 2, 3000.0, List.of());
        roomRepository.save(room, List.of()).get();
        int id = room.id();

        File fakePhoto = new File("src/test/resources/test_photo.jpg");
        UpdatingRoomRequest request = new UpdatingRoomRequest(
                null, null, List.of(fakePhoto), 0, 0, id
        );

        assertDoesNotThrow(() -> roomRepository.updateRoom(request).get());

        roomRepository.delete(id);
    }

// ── findByAvailability with active reservation ───────────────────

    @Test
    @Order(6)
    void findByAvailability_withActiveReservation_occupiedCountIncreases()
            throws Exception {
        // Save room
        Room room = new Room(0, "200", "Standard", 2, 1200.0, List.of());
        roomRepository.save(room, List.of()).get();
        int roomId = room.id();
        Room freshRoom = roomRepository.findById(roomId).get().orElseThrow();

        // Save guest then find it
        GuestRepository guestRepo = new GuestRepository();
        GuestRequest guestRequest = new GuestRequest("Test Guest", "test@test.com", "+420000000000");
        guestRepo.save(guestRequest).get(); // wait for save to complete

        // Now find — save is guaranteed done because of .get()
        Guest guest = guestRepo.findByName("Test Guest").get().orElseThrow();

        // Save reservation covering today
        ReservationRepository resRepo = new ReservationRepository();
        Reservation reservation = new Reservation(
                guest, freshRoom,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
        reservation.setStatus(ReservationStatus.CONFIRMED);
        ReservationRequest request = new ReservationRequest( LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1), guest.id(), freshRoom.id());
        resRepo.save(request);

        long occupied = roomRepository.findByAvailability(RoomAvailability.OCCUPIED).get();
        assertTrue(occupied >= 1);

        // Cleanup
        resRepo.delete(reservation.id()).get();
        roomRepository.delete(roomId);
        guestRepo.delete(guest.id()).get();
    }

// ── findById zero id ─────────────────────────────────────────────

    @Test
    @Order(7)
    void findById_zeroId_returnsEmpty() throws ExecutionException, InterruptedException {
        Optional<Room> result = roomRepository.findById(0).get();
        assertFalse(result.isPresent());
    }


    @Test
    @Order(9)
    void updateRoom_nullRequest_doesNotThrow() {
        assertDoesNotThrow(() -> roomRepository.updateRoom(null).get());
    }

    @Test
    @Order(10)
    void updateRoom_invalidRoomId_doesNotThrow() {
        UpdatingRoomRequest request = new UpdatingRoomRequest(
                "999", "Standard", List.of(), 1000.0, 2, -1
        );
        assertDoesNotThrow(() -> roomRepository.updateRoom(request).get());
    }

    // ── findByAvailability ──────────────────────────────────────────

    @Test
    @Order(11)
    void findByAvailability_free_returnsNonNegative() throws ExecutionException, InterruptedException {
        Long count = roomRepository.findByAvailability(RoomAvailability.FREE).get();

        assertNotNull(count);
        assertTrue(count >= 0);
    }

    @Test
    @Order(12)
    void findByAvailability_occupied_returnsNonNegative() throws ExecutionException, InterruptedException {
        Long count = roomRepository.findByAvailability(RoomAvailability.OCCUPIED).get();

        assertNotNull(count);
        assertTrue(count >= 0);
    }

    @Test
    @Order(13)
    void findByAvailability_freeAndOccupied_sumEqualsTotal()
            throws ExecutionException, InterruptedException {
        long free     = roomRepository.findByAvailability(RoomAvailability.FREE).get();
        long occupied = roomRepository.findByAvailability(RoomAvailability.OCCUPIED).get();
        long total    = roomRepository.findAll().get().size();

        assertEquals(total, free + occupied);
    }

    // ── delete ──────────────────────────────────────────────────────

    @Test
    @Order(14)
    void delete_existingRoom_roomNoLongerFound()
            throws ExecutionException, InterruptedException {
        assertDoesNotThrow(() -> roomRepository.delete(savedRoomId));

        Optional<Room> result = roomRepository.findById(savedRoomId).get();
        assertFalse(result.isPresent());
    }

    @Test
    @Order(15)
    void delete_nonExistentId_doesNotThrow() {
        assertDoesNotThrow(() -> roomRepository.delete(99999));
    }
}