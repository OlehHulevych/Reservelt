package model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "reservations")
public class Reservation{
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private int id;
        @ManyToOne
        @JoinColumn(name = "guest_id", nullable = false)
        private Guest guest;
        @ManyToOne
        @JoinColumn(name = "room_id", nullable = false)
        private Room room;

        @Column(name="check_in", nullable = false)
        private LocalDate checkIn;
        @Column(name="check_out", nullable = false)
        private LocalDate checkOut;
        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private ReservationStatus status = ReservationStatus.PENDING;

        public Reservation () {}
        public Reservation(Guest guest, Room room,
                           LocalDate checkIn, LocalDate checkOut) {
            this.guest    = guest;
            this.room     = room;
            this.checkIn  = checkIn;
            this.checkOut = checkOut;
        }

        public int id()                   { return id; }
        public Guest guest()              { return guest; }
        public Room room()                { return room; }
        public int guestId()              { return guest != null ? guest.id() : 0; }
        public int roomId()               { return room  != null ? room.id()  : 0; }
        public LocalDate checkIn()        { return checkIn; }
        public LocalDate checkOut()       { return checkOut; }
        public ReservationStatus status() { return status; }

        public void setGuest(Guest guest){this.guest=guest;}
        public void setRoom (Room room){this.room = room;}
        public void setCheckIn(LocalDate checkIn){this.checkIn = checkIn;}
        public void setCheckOut(LocalDate checkOut){this.checkOut = checkOut;}
        public void setStatus(ReservationStatus status) {this.status = status;}
}
