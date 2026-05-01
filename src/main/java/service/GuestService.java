package service;

import Requests.GuestRequest;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Guest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.GuestRepository;

public class GuestService {

    public static Logger logger = LoggerFactory.getLogger(GuestService.class);
    public GuestRepository _guestRepository;
    public ReservationService _reservationService;
    public ObservableList<Guest> guests = FXCollections.observableArrayList();

    public GuestService(GuestRepository guestRepository){
        _guestRepository = guestRepository;
    }

    public void setReservationService(ReservationService reservationService){
        _reservationService = reservationService;
    }


    public void loadAll(){
        _guestRepository.findAll().thenAccept(list->Platform.runLater(()->{
            guests.setAll(list);
            logger.info("Loaded {} guest ",list.size());
        })).exceptionally(e->{
            logger.error("Failed to fetch guest error {}",e.getMessage());
            return null;
        });
    }

    public void addGuest(GuestRequest guestRequest){
        if(guestRequest==null){
            logger.warn("There is no request to create new guest");
            return;
        }
        _guestRepository.save(guestRequest).thenAccept(success-> Platform.runLater(()->{
            if(success){
                loadAll();
                logger.info("The guest with name {} was added",guestRequest.name());
            }
            else{
                logger.warn("Failed add guest");

            }

        })).exceptionally(e->{
            logger.error("Failed to add gust error {}",e.getMessage());
           return null;
        });
    }

    public void remove(Guest guest){
        if(guest==null){
            logger.warn("There is no guest to remove");
        }
        _guestRepository.delete(guest.id()).thenAccept(success->Platform.runLater(()->{
            if(success){
                guests.remove(guest);
                _reservationService.loadAll();
                loadAll();
                logger.info("The guest with name {} was deleted", guest.name());
            }
            else{
                logger.warn("Failed to remove guest");
            }
        })).exceptionally(e->{
            logger.error("Something went wrong during removing guest {}",e.getMessage());
            return null;
        });
    }

    public ObservableList<Guest> getGuests(){
        return guests;
    }
}
