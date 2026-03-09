package service;


import Interfaces.IReservationRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Reservation;
import org.slf4j.LoggerFactory;

import java.util.logging.Logger;

public class ReservationService {
    private static final Logger logger = (Logger) LoggerFactory.getLogger(ReservationService.class);

    private final IReservationRepository reservationRepository;
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();

    public ReservationService(IReservationRepository ReservationRepository) {
        this.reservationRepository = ReservationRepository;
    }

    public void create(Reservation r){

    }

    public void cancel(int id){

    }

    private void checkConflicts(Reservation r){

    }

    public ObservableList<Reservation> getReservations(){
        return reservations;
    }
}
