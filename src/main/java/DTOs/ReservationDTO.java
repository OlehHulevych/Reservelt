package DTOs;

import model.Reservation;
import model.ReservationStatus;

import java.time.LocalDate;

// ✅ add roomId field
public record ReservationDTO(
        int id,
        int roomId,        // ← add this
        String guestName,
        String photoPath,
        String number,
        LocalDate checkIn,
        LocalDate checkOut,
        ReservationStatus status
) {
    public static ReservationDTO from(Reservation r) {
        return new ReservationDTO(
                r.id(),
                r.roomId(),    // ← add this
                r.guest()  != null ? r.guest().name()  : "Unknown",
                r.room()   != null && !r.room().photoList().isEmpty()
                        ? r.room().photoList().get(0).path() : "",
                r.room()   != null ? r.room().number() : "Unknown",
                r.checkIn(),
                r.checkOut(),
                r.status()
        );
    }
}
