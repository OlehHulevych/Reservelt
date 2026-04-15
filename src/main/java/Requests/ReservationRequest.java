package Requests;

import java.time.LocalDate;

public record ReservationRequest(LocalDate checkIn, LocalDate checkOut, int guestId, int roomId) { }
