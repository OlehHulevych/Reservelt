package repository;

import DTOs.ReservationDTO;
import Requests.GuestRequest;
import Requests.ReservationRequest;
import model.Guest;
import model.Reservation;
import model.ReservationStatus;
import model.Room;
import org.junit.jupiter.api.*;
import util.HibernateUtil;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReservationRepositoryTest {

    private static ReservationRepository reservationRepository;
    private static RoomRepository        roomRepository;
    private static GuestRepository       guestRepository;

    private static int savedRoomId;
    private static int savedGuestId;
    private static int savedReservationId;

    @BeforeAll
    static void setUp() throws SQLException {
        reservationRepository = new ReservationRepository();
        roomRepository        = new RoomRepository();
        guestRepository       = new GuestRepository();
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    // ── helpers ─────────────────────────────────────────────────────

    private static Room createAndSaveRoom(String number) throws Exception {
        Room room = new Room(0, number, "Standard", 2, 1500.0, List.of());
        roomRepository.save(room, List.of()).get();
        return roomRepository.findById(room.id()).get().orElseThrow();
    }

    private static Guest createAndSaveGuest(String name) throws Exception {
        GuestRequest req = new GuestRequest(name, name.replace(" ", "") + "@test.com", "+420000000000");
        guestRepository.save(req).get();
        return guestRepository.findByName(name).get().orElseThrow();
    }

    // ── save ────────────────────────────────────────────────────────

    @Test
    @Order(1)
    void save_validRequest_returnsReservation() throws Exception {
        Room  room  = createAndSaveRoom("301");
        Guest guest = createAndSaveGuest("John Doe");

        savedRoomId  = room.id();
        savedGuestId = guest.id();

        ReservationRequest request = new ReservationRequest(

                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                guest.id(), room.id()
        );

        Optional<Reservation> result = reservationRepository.save(request).get();

        assertTrue(result.isPresent());
        assertEquals(guest.id(), result.get().guestId());
        assertEquals(room.id(),  result.get().roomId());
        assertEquals(ReservationStatus.PENDING, result.get().status());
        savedReservationId = result.get().id();
    }

    @Test
    @Order(2)
    void save_nullRequest_returnsEmpty() throws ExecutionException, InterruptedException {
        Optional<Reservation> result = reservationRepository.save(null).get();
        assertFalse(result.isPresent());
    }

    @Test
    @Order(3)
    void save_checkInAfterCheckOut_returnsEmpty() throws Exception {
        Room  room  = createAndSaveRoom("302");
        Guest guest = createAndSaveGuest("Jane Doe");

        Optional<Reservation> result = reservationRepository.save(new ReservationRequest(

                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2),
                guest.id(), room.id()
        )).get();

        assertFalse(result.isPresent());
        roomRepository.delete(room.id());
        guestRepository.delete(guest.id()).get();
    }

    @Test
    @Order(4)
    void save_checkInEqualsCheckOut_returnsEmpty() throws Exception {
        Room  room  = createAndSaveRoom("303");
        Guest guest = createAndSaveGuest("Alice Smith");
        LocalDate date = LocalDate.now().plusDays(1);

        Optional<Reservation> result = reservationRepository.save(new ReservationRequest(
                 date, date,guest.id(), room.id()
        )).get();

        assertFalse(result.isPresent());
        roomRepository.delete(room.id());
        guestRepository.delete(guest.id()).get();
    }

    @Test
    @Order(5)
    void save_nonExistentGuest_returnsEmpty() throws Exception {
        Room room = createAndSaveRoom("304");

        Optional<Reservation> result = reservationRepository.save(new ReservationRequest(

                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                99999, room.id()
        )).get();

        assertFalse(result.isPresent());
        roomRepository.delete(room.id());
    }

    @Test
    @Order(6)
    void save_nonExistentRoom_returnsEmpty() throws Exception {
        Guest guest = createAndSaveGuest("Bob Brown");

        Optional<Reservation> result = reservationRepository.save(new ReservationRequest(

                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                guest.id(), 99999
        )).get();

        assertFalse(result.isPresent());
        guestRepository.delete(guest.id()).get();
    }

    @Test
    @Order(7)
    void save_conflictingReservation_returnsEmpty() throws Exception {
        Room  room  = createAndSaveRoom("305");
        Guest guest = createAndSaveGuest("Conflict Guest");

        reservationRepository.save(new ReservationRequest(

                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                guest.id(), room.id()
        )).get();

        Optional<Reservation> result = reservationRepository.save(new ReservationRequest(
                LocalDate.now().plusDays(3),
                LocalDate.now().plusDays(7),
                guest.id(), room.id()
        )).get();

        assertFalse(result.isPresent());
        roomRepository.delete(room.id());
        guestRepository.delete(guest.id()).get();
    }

    // ── findAll ─────────────────────────────────────────────────────

    @Test
    @Order(8)
    void findAll_doesNotThrow() {
        assertDoesNotThrow(() -> reservationRepository.findAll().get());
    }

    @Test
    @Order(9)
    void findAll_containsSavedReservation() throws ExecutionException, InterruptedException {
        List<ReservationDTO> result = reservationRepository.findAll().get();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().anyMatch(r -> r.id() == savedReservationId));
    }

    // ── findByDateRange ─────────────────────────────────────────────

    @Test
    @Order(10)
    void findByDateRange_validRange_returnsReservations() throws ExecutionException, InterruptedException {
        List<ReservationDTO> result = reservationRepository.findByDateRange(
                LocalDate.now(), LocalDate.now().plusDays(10)
        ).get();

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @Order(11)
    void findByDateRange_nullFrom_returnsNull() throws ExecutionException, InterruptedException {
        assertNull(reservationRepository.findByDateRange(null, LocalDate.now()).get());
    }

    @Test
    @Order(12)
    void findByDateRange_nullTo_returnsNull() throws ExecutionException, InterruptedException {
        assertNull(reservationRepository.findByDateRange(LocalDate.now(), null).get());
    }

    @Test
    @Order(13)
    void findByDateRange_rangeWithNoReservations_returnsNull() throws ExecutionException, InterruptedException {
        assertNull(reservationRepository.findByDateRange(
                LocalDate.now().plusYears(10),
                LocalDate.now().plusYears(10).plusDays(5)
        ).get());
    }

    @Test
    @Order(14)
    void findByDateRange_savedReservationInRange() throws ExecutionException, InterruptedException {
        List<ReservationDTO> result = reservationRepository.findByDateRange(
                LocalDate.now(), LocalDate.now().plusDays(10)
        ).get();

        assertNotNull(result);
        assertTrue(result.stream().anyMatch(r -> r.id() == savedReservationId));
    }

    @Test
    @Order(15)
    void findByDateRange_resultIsSortedByCheckIn() throws ExecutionException, InterruptedException {
        List<ReservationDTO> result = reservationRepository.findByDateRange(
                LocalDate.now(), LocalDate.now().plusYears(1)
        ).get();

        if (result != null && result.size() > 1) {
            for (int i = 0; i < result.size() - 1; i++) {
                assertFalse(result.get(i).checkIn().isAfter(result.get(i + 1).checkIn()));
            }
        }
    }

    // ── updateStatus ────────────────────────────────────────────────

    @Test
    @Order(16)
    void updateStatus_validId_updatesStatus() throws ExecutionException, InterruptedException {
        reservationRepository.updateStatus(savedReservationId, ReservationStatus.CONFIRMED).get();

        List<ReservationDTO> all = reservationRepository.findAll().get();
        ReservationDTO dto = all.stream()
                .filter(r -> r.id() == savedReservationId)
                .findFirst().orElseThrow();

        assertEquals(ReservationStatus.CONFIRMED, dto.status());
    }

    @Test
    @Order(17)
    void updateStatus_invalidId_doesNotThrow() {
        assertDoesNotThrow(() ->
                reservationRepository.updateStatus(-1, ReservationStatus.CANCELLED).get());
    }

    @Test
    @Order(18)
    void updateStatus_nonExistentId_doesNotThrow() {
        assertDoesNotThrow(() ->
                reservationRepository.updateStatus(99999, ReservationStatus.CANCELLED).get());
    }

    @Test
    @Order(19)
    void updateStatus_allStatuses_doesNotThrow() {
        for (ReservationStatus status : ReservationStatus.values()) {
            assertDoesNotThrow(() ->
                    reservationRepository.updateStatus(savedReservationId, status).get());
        }
    }

    // ── delete ──────────────────────────────────────────────────────

    @Test
    @Order(20)
    void delete_validId_deletesReservation() throws ExecutionException, InterruptedException {
        reservationRepository.delete(savedReservationId).get();

        List<ReservationDTO> all = reservationRepository.findAll().get();
        if (all != null) {
            assertTrue(all.stream().noneMatch(r -> r.id() == savedReservationId));
        }
    }

    @Test
    @Order(21)
    void delete_invalidId_doesNotThrow() {
        assertDoesNotThrow(() -> reservationRepository.delete(-1).get());
    }

    @Test
    @Order(22)
    void delete_nonExistentId_doesNotThrow() {
        assertDoesNotThrow(() -> reservationRepository.delete(99999).get());
    }

    @Test
    @Order(23)
    void delete_alreadyDeletedId_doesNotThrow() {
        assertDoesNotThrow(() -> reservationRepository.delete(savedReservationId).get());
    }

    // ── cleanup ─────────────────────────────────────────────────────

    @Test
    @Order(24)
    void cleanup_roomAndGuest() throws Exception {
        roomRepository.delete(savedRoomId);
        guestRepository.delete(savedGuestId).get();
        assertTrue(true);
    }
}