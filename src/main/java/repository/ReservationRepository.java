package repository;

import Interfaces.IReservationRepository;
import model.Reservation;
import model.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

public class ReservationRepository implements IReservationRepository {
    @Override
    public boolean save(Reservation r) {
        return false;
    }

    @Override
    public List<Reservation> findAll() {
        return List.of();
    }

    @Override
    public List<Reservation> findByDateRange(LocalDate from, LocalDate to) {
        return List.of();
    }

    @Override
    public void updateStatus(int id, ReservationStatus status) {

    }

    @Override
    public void delete(int id) {

    }
}
