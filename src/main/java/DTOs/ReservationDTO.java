package DTOs;

import java.time.LocalDate;

public record ReservationDTO(String guestName, String photoPath, String number,LocalDate checkIn, LocalDate checkOut){}
