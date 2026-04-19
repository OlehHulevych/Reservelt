package repository;

import Exceptions.GuestNotFoundException;
import Interfaces.IGuestRepository;
import Requests.GuestRequest;
import model.Guest;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GuestRepository implements IGuestRepository {
    private static final Logger logger = LoggerFactory.getLogger(GuestRepository.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    public GuestRepository() throws SQLException {

    }
    @Override
    public CompletableFuture<Boolean> save(GuestRequest request) {
        return CompletableFuture.supplyAsync(()->{
            if(request==null){
                logger.error("There are no data for creating user");
                return false;
            }

            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction tx = session.beginTransaction();
                Guest guest = new Guest();
                guest.setName(request.name());
                guest.setEmail(request.email());
                guest.setPhone(request.phone());
                session.persist(guest);
                tx.commit();
            }
            catch(Exception e){
                logger.error(e.getMessage());
                return false;
            }
            logger.info("The guest was saved");
            return true;
        },executor);
    }

    @Override
    public CompletableFuture<Optional<Guest>> findById(int id) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(id<=0){
                    throw new Exception("id is blank or emptly");
                }
                try(Session session = HibernateUtil.getSessionFactory().openSession()){
                   Guest guest = session.get(Guest.class, id);
                    if(guest==null){
                        logger.error("The user is not found");
                        return Optional.empty();
                    }
                    logger.info("id    : {}", guest.id());
                    logger.info("name  : {}", guest.name());
                    logger.info("email : {}", guest.email());
                    logger.info("phone : {}", guest.phone());
                    return Optional.of(guest);
                }
            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return Optional.empty();

        },executor);

    }

    @Override
    public CompletableFuture<Optional<Guest>> findByName(String username) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(username==null){
                    throw new Exception("username is blank or emptly");
                }

                try(Session session = HibernateUtil.getSessionFactory().openSession()){
                    Guest guest = session.createQuery("FROM Guest WHERE name =:name", Guest.class).setParameter("name", username).uniqueResult();
                    if(guest==null){
                        System.err.println("The guest is not found");
                        return Optional.empty();
                    }
                    logger.info("id    : {}", guest.id());
                    logger.info("name  : {}", guest.name());
                    logger.info("email : {}", guest.email());
                    logger.info("phone : {}", guest.phone());
                    return Optional.of(guest);
                }
            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return Optional.empty();

        },executor);
    }

    @Override
    public CompletableFuture<List<Guest>> findAll() {
        return CompletableFuture.supplyAsync(()->{
            try(Session session = HibernateUtil.getSessionFactory().openSession() ) {
                List<Guest> guests = session.createQuery("FROM Guest g", Guest.class).list();
                if(guests.isEmpty()){
                    logger.warn("There is no any guests");
                    return List.of();

                }
                return guests;
            } catch (Exception e) {
                logger.error(e.getMessage());
                throw new RuntimeException(e);
            }
        },executor);
    }

    @Override
    public CompletableFuture<Boolean> delete(int id) {
        return CompletableFuture.supplyAsync(()->{
            if(id<=0){
                logger.error("Id is empty or invalid");
                return false;
            }
            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction ts  = session.beginTransaction();
                Guest guest = session.get(Guest.class, id);
                if(guest==null){
                    logger.error("The guest is not found");
                    return false;
                }
                session.remove(guest);
                ts.commit();
                logger.info("The user was deleted");
                return true;

            }
            catch (Exception e){
                logger.error(e.getMessage());
                return false;
            }
        },executor);
    }
}
