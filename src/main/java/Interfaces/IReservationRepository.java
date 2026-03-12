package Interfaces;

import model.Reservation;
import model.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository {
    public boolean save(Reservation r);
    public List<Reservation> findAll();
    public List<Reservation> findByDateRange(LocalDate from, LocalDate to);
    public void updateStatus(int id, ReservationStatus status);
    public void delete(int id);
}
