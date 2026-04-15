package Exceptions;

import java.time.LocalDate;

public class ReservationConflictException extends RuntimeException {
    public ReservationConflictException(int roomId, LocalDate checkIn, LocalDate checkOut) {
        super("Room with id: "+roomId+" is already booked from "+checkIn + " to "+checkOut);
    }
}
