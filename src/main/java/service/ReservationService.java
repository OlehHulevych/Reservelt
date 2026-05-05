package service;


import DTOs.ReservationDTO;
import Interfaces.Repositories.IReservationRepository;
import Requests.ReservationRequest;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Reservation;
import model.ReservationStatus;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ReservationService {
    private static final Logger logger =  LoggerFactory.getLogger(ReservationService.class);

    private final IReservationRepository reservationRepository;
    private final ObservableList<ReservationDTO> reservations = FXCollections.observableArrayList();

    public ReservationService(IReservationRepository ReservationRepository) {
        this.reservationRepository = ReservationRepository;
    }

    public void loadAll() {
        reservationRepository.findAll().thenAccept(list -> Platform.runLater(() -> {
            if (list != null) {
                reservations.setAll(list);
                logger.info("The {} reservations were received", list.size());
            } else {
                reservations.clear();
                logger.warn("No reservations found");
            }
        }));
    }
    public void loadByDateRange(LocalDate checkIn, LocalDate checkOut){
        if(checkIn==null || checkOut==null){
            logger.warn("Invalid date range");
            return;
        }
        if (checkIn.isAfter(checkOut)) {
            logger.warn("Check-in {} is after check-out {}", checkIn, checkOut);
            return;
        }

        reservationRepository.findByDateRange(checkIn, checkOut).thenAccept(list -> Platform.runLater(()->{
            if(list==null){
                logger.warn("findByDateRange returned null");
                reservations.setAll(List.of());
                return;
            }
            reservations.setAll(list);
            logger.info("Loaded {} reservations between {} and {}",
                    list.size(), checkIn, checkOut);
        }))
                .exceptionally(e->{
                    logger.error("Failed to fetch reservation by date range ");
                    return null;
                });
    }

    public CompletableFuture<Optional<Reservation>> create(ReservationRequest request) {
        if (request == null) {
            logger.warn("There is no data for creating the reservation");
            return CompletableFuture.completedFuture(Optional.empty());
        }

        return reservationRepository.save(request)
                .thenApply(result -> {
                    if (result.isPresent()) {
                        Reservation saved = result.get();
                        Platform.runLater(() -> {
                            reservations.add(ReservationDTO.from(saved));
                            logger.info("Reservation booked for room {}",
                                    saved.room() != null ? saved.room().number() : saved.roomId());
                        });
                    } else {
                        logger.warn("Cannot make booking");
                    }
                    return result;
                })
                .exceptionally(e -> {
                    logger.error("Failed to book room", e);
                    return Optional.empty();
                });
    }

    public void cancel(int id){
        if(id<0){
            logger.warn("There is no id for cancellation");
            return;
        }
       reservationRepository.updateStatus(id, ReservationStatus.CANCELLED).thenRun(()->{
           reservations.stream().filter(r->r.id() == id)
                   .findFirst().ifPresentOrElse(r->{
                       ReservationDTO newItem = new ReservationDTO(r.id(),r.roomId(), r.guestName(), r.photoPath(),r.number(),r.checkIn(),r.checkOut(),ReservationStatus.CANCELLED);
                       int index = reservations.indexOf(r);
                       reservations.set(index,newItem);
                       reservations.remove(r);
                       logger.info("Reservation cancelled");
                   },()->logger.warn("Reservation {} not found in list", id));
       }).exceptionally(e->{
           logger.error("Failed to cancel reservation {}", id);
           return  null;
       });
    }

    public void changeStatus(int id, ReservationStatus reservationStatus){
        if(id<0 || reservationStatus == null){
            logger.warn("Id is required");
            return;
        }
        reservationRepository.updateStatus(id, reservationStatus).thenRun(()->Platform.runLater(()->{
           for(int i =0;i<reservations.size();i++){
               ReservationDTO r = reservations.get(i);
               if(r.id() == id){
                   reservations.set(i,new ReservationDTO(
                           r.id(),
                           r.roomId(),
                           r.guestName(),
                           r.photoPath(),
                           r.number(),
                           r.checkIn(),
                           r.checkOut(),
                           reservationStatus    ));
                   logger.info("Reservation {} updated to {}", id, reservationStatus);
                   break;
               }
           }

        })).exceptionally(e -> {
            logger.error("Failed to update status for reservation {}", id, e);
            return null;
        });
    }

    public void remove(ReservationDTO reservationDTO){
        if(reservationDTO==null || reservationDTO.id() <0){
            logger.warn("There is no any reservation for deletion");
            return;
        }
        try{
            reservationRepository.delete(reservationDTO.id());
            Platform.runLater(()->{
                reservations.removeIf(r->r.id()==reservationDTO.id());
                logger.info("Reservation {} removed", reservationDTO.id());
            });
        }
        catch (Exception e){
            logger.error("Failed to delete reservation");
        }

    }





    public ObservableList<ReservationDTO> getReservations(){
        return reservations;
    }
}
