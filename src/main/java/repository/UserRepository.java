package repository;
import DTOs.StaffDTO;

import Interfaces.Repositories.IUserRepository;
import enums.Role;
import model.Staff;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;
import util.PasswordService;
import org.slf4j.Logger;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class UserRepository implements IUserRepository {
    private final Logger logger = LoggerFactory.getLogger(UserRepository.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(2);



    public UserRepository() throws SQLException {

    }
    @Override
    public CompletableFuture<Optional<StaffDTO>> save(String username, String password, String role, String email, String phone)  {
       return CompletableFuture.supplyAsync(()->{
           try{
               String hashedPassword = PasswordService.hashPassword(password);
               try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                   Transaction tr = session.beginTransaction();
                   Staff newUser = new Staff();
                   newUser.setUsername(username);
                   newUser.setPasswordHash(hashedPassword);
                   newUser.setEmail(email);
                   newUser.setPhone(phone);
                   newUser.setRole(Role.valueOf(role.toUpperCase()));
                   session.persist(newUser);
                   tr.commit();
                   logger.info("user_name "+username);
                   logger.info("user_email "+email);
                   logger.info("user_phone "+phone);
                   logger.info("user_role "+role);
                   return Optional.of(new StaffDTO(newUser.username(), newUser.email(), newUser.phone(), newUser.role().label()));
               }

           }
           catch (Exception e){
               logger.error(e.getMessage());
               return Optional.empty();
           }


       },executor);


    }



    @Override
    public CompletableFuture<Optional<Staff>> findByUsername(String username) {
        return CompletableFuture.supplyAsync(() -> {
            if (username == null || username.isBlank()) return Optional.empty();
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Staff user = session.createQuery(
                                "FROM Staff WHERE username = :username", Staff.class)
                        .setParameter("username", username)
                        .uniqueResult();
                return Optional.ofNullable(user);
            } catch (Exception e) {
                logger.error("Failed to find user by username", e);
                return Optional.empty();
            }
        }, executor);
    }


    @Override
    public CompletableFuture<Optional<StaffDTO>> findById(int id) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(id==0){
                    logger.error("There is no id for getting user");
                    throw new Exception("id is blank or emptly");
                }
                try(Session session = HibernateUtil.getSessionFactory().openSession()){
                    Staff user = null;
                    user = session.get(Staff.class, id);

                    if(user==null){
                        logger.warn("The user is not found");
                        return Optional.empty();
                    }
                    return Optional.of(new StaffDTO(user.username(), user.email(), user.phone(), user.role().label()));
                }
            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return Optional.empty();

        },executor);
    }

    @Override
    public CompletableFuture<List<StaffDTO>> findAll() {
        return CompletableFuture.supplyAsync(()->{
            try(Session session = HibernateUtil.getSessionFactory().openSession()) {
                List<Staff> users = session.createQuery(
                        "FROM Staff r ", Staff.class
                ).list();
                return users.stream().map(u->new StaffDTO(u.username(), u.email(),u.phone(),u.role().label())).toList();
            } catch (Exception e) {
                logger.error("Failed to load users", e);
                throw new RuntimeException(e);
            }
        },executor);
    }

    @Override
    public CompletableFuture<Boolean> delete(int id) {
        return CompletableFuture.supplyAsync(()->{
            if(id<=0){
                System.err.println("Id is empty or invalid");
            }

            try(Session session = HibernateUtil.getSessionFactory().openSession()){
                Transaction tx = session.beginTransaction();
                Staff user = session.get(Staff.class, id);
                if(user==null){
                    logger.error("The user is not found ");
                    return false;
                }
                session.remove(user);
                tx.commit();
                return true;
            }
            catch (Exception e){
                System.err.println(e.getMessage());
                return false;
            }
        },executor);
    }
}
