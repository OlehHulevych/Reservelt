package repository;

import Interfaces.IReservationRepository;
import model.Reservation;
import model.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

public class ReservationRepository implements IReservationRepository {
    @Override
    public void save(Reservation r) {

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
