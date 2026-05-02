package repository;

import Interfaces.Repositories.IRoomReservation;
import Requests.UpdatingRoomRequest;
import enums.RoomAvailability;
import model.Reservation;
import model.ReservationStatus;
import model.Room;
import model.RoomPhoto;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;
import util.PhotoService;
import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;

public class RoomRepository implements IRoomReservation {
    private static final Logger logger = LoggerFactory.getLogger(RoomRepository.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final PhotoService _photoService;

    public RoomRepository() throws SQLException {
        _photoService = new PhotoService();


    }
    @Override
    public CompletableFuture<Boolean> save(Room room, List<File> photos) {
        return CompletableFuture.supplyAsync(()-> {
            if (room == null) {
                logger.warn("Cannot save — room is null");
                return false;
            }
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction ts = session.beginTransaction();
                session.persist(room);
                session.flush();
                ts.commit();
                logger.info("Room {} saved", room.number());
                if(!photos.isEmpty()){
                    _photoService.savePhotos(photos, room.id());
                }
                return true;
            }catch (Exception e){
                logger.error("Failed to save room {} "+room.id(), e.getMessage());
                return false;
            }
        }, executor);



    }

    @Override
    public CompletableFuture<List<Room>> findAll() {
        return CompletableFuture.supplyAsync(()->{
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                return session.createQuery(
                        "FROM Room r LEFT JOIN FETCH r.photos", Room.class
                ).list();
            }
            catch (Exception e){
                logger.error("Failed to get rooms ", e);
                throw new RuntimeException(e);
            }
        },executor);
    }


    @Override
    public void delete(int id) throws ExecutionException, InterruptedException {
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            Transaction tx = session.beginTransaction();
            Room room = session.createQuery("SELECT r FROM Room r LEFT JOIN FETCH r.photos WHERE r.id = :id ", Room.class).setParameter("id", id).uniqueResult();
            if(room!=null){
                List<RoomPhoto> photos = room.photoList();
                for(RoomPhoto photo:photos){
                    _photoService.deletePhoto(photo);
                }
                session.remove(room);
                logger.info("Room {} deleted", id);
            }
            else{
                logger.warn("Room {} not found for deletion", id);
            }
            tx.commit();
        }
        catch (Exception e){
            logger.warn("Failed to delete room {}",id, e);
        }

    }

    @Override
    public CompletableFuture<Optional<Room>> findById(int id) {
        return CompletableFuture.supplyAsync(()->{
            if(id<=0){
                return Optional.empty();
            }
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Room room = session.get(Room.class, id);
                return Optional.ofNullable(room);
            }
            catch (Exception e){
                logger.error("Failed to find room {}", id, e);
                return Optional.empty();
            }

        }
        );}

    @Override
    public CompletableFuture<Long> findByAvailability(RoomAvailability availability) {
        return CompletableFuture.supplyAsync(()->{

            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                if(availability == RoomAvailability.FREE){
                    return session.createQuery("SELECT COUNT(r) FROM Room r" +
                                    "                WHERE r.id NOT IN (" +
                                    "                    SELECT res.room.id FROM Reservation res" +
                                    "                    WHERE res.status != :cancelled" +
                                    "                    AND res.checkIn <= :now" +
                                    "                    AND res.checkOut > :now" +
                                    "                )", Long.class).setParameter("cancelled", ReservationStatus.CANCELLED)
                            .setParameter("now", LocalDate.now()).uniqueResult();
                }
                else{
                    return session.createQuery("SELECT COUNT(r) FROM Room r WHERE r.id " +
                            " IN  (SELECT res.room.id FROM Reservation res WHERE res.status != :cancelled " +
                            "AND res.checkIn <=:now " +
                            "AND res.checkOut>:now) ", Long.class).setParameter("cancelled", ReservationStatus.CANCELLED)
                            .setParameter("now",LocalDate.now()).uniqueResult();

                }
            }
            catch (Exception e){
                logger.error("Failed to find free rooms");
            }
        return 0L;
        },executor);
    }
    @Override
    public CompletableFuture<Void> updateRoom(UpdatingRoomRequest request) {
        return CompletableFuture.runAsync(()->{
            if(request==null || request.roomId()<0){
                logger.warn("Room is requierd");
                return;
            };
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction ts = session.beginTransaction();
                Room room = session.get(Room.class, request.roomId());
                if(request.price()>0) room.setPrice(request.price());
                if(request.capacity()>0) room.setCapacity(request.capacity());
                if(request.number() != null) room.setNumber(request.number());
                if(request.type()!=null) room.setType(request.type());

                ts.commit();
            } catch (Exception e) {
                logger.error("Failed during updating room");
            }
            if(!request.newPhotos().isEmpty()){
                _photoService.savePhotos(request.newPhotos(), request.roomId());
            }
        });
    }



}
