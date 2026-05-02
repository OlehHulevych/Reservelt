package Interfaces.Repositories;

import DTOs.ReservationDTO;
import Requests.ReservationRequest;
import Requests.UpdatingRoomRequest;
import model.Reservation;
import model.ReservationStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface IReservationRepository {
    public CompletableFuture<Optional<Reservation>> save(ReservationRequest r);
    public CompletableFuture<List<ReservationDTO>> findAll();
    public CompletableFuture<List<ReservationDTO>> findByDateRange(LocalDate from, LocalDate to);
    public CompletableFuture<Void> updateStatus(int id, ReservationStatus status);
    public CompletableFuture<Void> delete(int id);
}
