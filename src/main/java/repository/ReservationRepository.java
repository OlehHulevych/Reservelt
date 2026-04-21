package repository;

import DTOs.ReservationDTO;
import Exceptions.DatabaseException;
import Exceptions.ReservationConflictException;
import Interfaces.IReservationRepository;
import Requests.ReservationRequest;
import model.Guest;
import model.Reservation;
import model.ReservationStatus;
import model.Room;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

import javax.swing.text.html.Option;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class ReservationRepository implements IReservationRepository {
    private static final Logger logger = LoggerFactory.getLogger(ReservationRepository.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    @Override
    public CompletableFuture<Optional<Reservation>> save(ReservationRequest r) {
        return CompletableFuture.supplyAsync(()->{
            try {
                if (r == null) {
                    logger.warn("The form for creating reservation is empty please try again");
                    throw new IllegalArgumentException("There reservation data is empty");
                }
                if (r.checkIn().isAfter(r.checkOut()) || r.checkOut().isEqual(r.checkIn()) || r.checkOut().isBefore(r.checkIn())) {
                    logger.warn("Invalid dates - check-in must be before check-out");
                    throw new ReservationConflictException(r.roomId(), r.checkIn(), r.checkOut());
                }


                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Transaction ts = session.beginTransaction();
                    Guest guest = session.get(Guest.class, r.guestId());
                    if (guest == null) {
                        ts.rollback();
                        logger.warn("The guest is not found");
                        return Optional.empty();
                    }
                    Room room = session.get(Room.class, r.roomId());
                    if(room==null){
                        ts.rollback();
                        logger.warn("The room is not found");
                        return Optional.empty();
                    }

                    Reservation reservation = new Reservation();
                    reservation.setGuest(guest);
                    reservation.setRoom(room);
                    reservation.setCheckIn(r.checkIn());
                    reservation.setCheckOut(r.checkOut());
                    reservation.setStatus(ReservationStatus.PENDING);
                    session.persist(reservation);
                    ts.commit();
                    return Optional.of(reservation);



                } catch (Exception e) {
                    logger.error("Failed to save reservation ", e);
                    return Optional.empty();
                }
            }
           catch (ReservationConflictException | IllegalArgumentException e){
               logger.warn("Validation Failed "+e.getMessage());
           }
            return Optional.empty();
        },executor);
    }


    @Override
    public CompletableFuture<List<ReservationDTO>> findAll() {
        return CompletableFuture.supplyAsync(()->{
           try(Session session = HibernateUtil.getSessionFactory().openSession()) {

               org.hibernate.query.Query<Reservation> query = session.createQuery(
                       "SELECT r FROM Reservation r " +
                               "JOIN FETCH r.guest " +
                               "JOIN FETCH r.room " +
                               "LEFT JOIN FETCH r.room.photos",
                       Reservation.class
               );
               List<ReservationDTO> reservations = query.stream()
                       .map(r-> new ReservationDTO(r.id(),r.roomId(),r.guest().name(), r.room().photoList().getFirst().path(),
                               r.room().number(), r.checkIn(), r.checkOut(),r.status())).toList();
               if(reservations.isEmpty()){
                   logger.warn("There is no any reservation");
                   return null;
               }
               logger.info("The reservations are fetched");
               return reservations;
           } catch (Exception e) {
               throw new RuntimeException(e);
           }
        },executor);
    }

    @Override
    public CompletableFuture<List<ReservationDTO>> findByDateRange(LocalDate from, LocalDate to) {
        return CompletableFuture.supplyAsync(()->{
            if(from==null || to==null){
                logger.error("There is no data range.Please try again later");
                return null;
            }
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                org.hibernate.query.Query<Reservation> query = session.createQuery("SELECT r FROM Reservation r "
                +"JOIN FETCH r.guest "
                +"JOIN FETCH r.room "
                + "LEFT JOIN FETCH r.room.photos "
                +"WHERE r.checkIn>=:from "
                +"AND r.checkOut<=:to "
                +"ORDER BY r.checkIn", Reservation.class).setParameter("from", from).setParameter("to", to);

                List<ReservationDTO> reservations = query.stream()
                        .map(r-> new ReservationDTO(r.id(),r.roomId(),r.guest().name(), r.room().photoList().getFirst().path(),
                                r.room().number(), r.checkIn(), r.checkOut(), r.status())).toList();

                if(reservations.isEmpty()){
                    logger.warn("There is no reservation in this date range ");
                    return null;
                }
                logger.info("The reservations are fetched");
                return reservations;


            } catch (Exception e) {
                logger.error("Something went wrong "+e.getMessage());
                throw new RuntimeException(e);
            }
        },executor);

    }

    @Override
    public CompletableFuture<Void> updateStatus(int id, ReservationStatus status) {
        return CompletableFuture.runAsync(()->{
            if(id<1){
                logger.error("There is no id for updating status");
            }
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction tx=  session.beginTransaction();
                Reservation reservation = session.get(Reservation.class, id);
                if(reservation==null){
                    logger.warn("There is no reservation for updating status");
                    return;
                }
                reservation.setStatus(status);
                tx.commit();
                logger.info("The status of the reservation {} was updated on {}",id,status.name());
            }
            catch (Exception e){
                logger.warn("Something went wrong {}", e.getMessage());
            }
        });
    }

    @Override
    public CompletableFuture<Void> delete(int id) {
        return CompletableFuture.runAsync(()->{
            if(id<1){
                logger.error("There is no id for updating status");
                return;
            }
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction tx = session.beginTransaction();
                Reservation reservation = session.get(Reservation.class, id);
                if(reservation == null){
                    tx.rollback();
                    logger.warn("There is not reservation for deletion");
                    return;
                }
                session.remove(reservation);
                tx.commit();
                logger.info("The reservation was deleted");


            }
            catch (Exception e){
                logger.warn("Something went wrong {}", e.getMessage());
            }
        },executor);
    }

}
