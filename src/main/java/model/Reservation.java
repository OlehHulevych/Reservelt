package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Reservation (int id, User guest, Room room, LocalDate checkIn, LocalDate checkOut){
    public long nights (){
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double totalPrice (){
        return nights() * room.pricePerNight();
    }
}

;
