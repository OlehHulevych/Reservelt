package repository;
import Interfaces.IUserRepository;
import model.Room;
import model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.LoggerFactory;
import util.HibernateUtil;
import util.PasswordService;
import org.slf4j.Logger;

import javax.swing.text.html.Option;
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
    public CompletableFuture<Optional<User>> save(String username, String password, String role, String email, String phone)  {
       return CompletableFuture.supplyAsync(()->{
           try{
               String hashedPassword = PasswordService.hashPassword(password);
               try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                   Transaction tr = session.beginTransaction();
                   User newUser = new User();
                   newUser.setUsername(username);
                   newUser.setPasswordHash(hashedPassword);
                   newUser.setEmail(email);
                   newUser.setPhone(phone);
                   session.persist(newUser);
                   tr.commit();
                   logger.info("user_name "+username);
                   logger.info("user_email "+email);
                   logger.info("user_phone "+phone);
                   logger.info("user_role "+role);
                   return Optional.of(newUser);
               }

           }
           catch (Exception e){
               logger.error(e.getMessage());
               return Optional.empty();
           }


       },executor);


    }

    @Override
    public CompletableFuture<Optional<User>> findByUsername(String username) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(username==null || username.isBlank()){
                    logger.warn("Username is null of empty");
                    return Optional.empty();
                }
                try(Session session = HibernateUtil.getSessionFactory().openSession()){
                    User user = session.createQuery(
                            "FROM User WHERE username = :username ", User.class)
                            .setParameter("username", username)
                            .uniqueResult();
                    if(user==null){
                        System.err.println("The user is not found");
                        return Optional.empty();
                    }
                    logger.info("id    : {}", user.id());
                    logger.info("name  : {}", user.username());
                    logger.info("email : {}", user.email());
                    logger.info("phone : {}", user.phone());
                    return Optional.ofNullable(user);
                }
            }
            catch (Exception e){
                logger.error(e.getMessage());
                return Optional.empty();
            }



        },executor);
    }


    @Override
    public CompletableFuture<Optional<User>> findById(int id) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(id==0){
                    logger.error("There is no id for getting user");
                    throw new Exception("id is blank or emptly");
                }
                try(Session session = HibernateUtil.getSessionFactory().openSession()){
                    User user = null;
                    Transaction tr = session.beginTransaction();
                    user = session.get(User.class, id);

                    if(user==null){
                        logger.warn("The user is not found");
                        return Optional.empty();
                    }
                    return Optional.of(user);
                }
            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return Optional.empty();

        },executor);
    }

    @Override
    public CompletableFuture<List<User>> findAll() {
        return CompletableFuture.supplyAsync(()->{
            try(Session session = HibernateUtil.getSessionFactory().openSession()) {
                return session.createQuery(
                        "FROM User r ", User.class
                ).list();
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
                User user = session.get(User.class, id);
                if(user==null){
                    logger.error("The user is not found ");
                    return false;
                }
                session.remove(user);
                return true;
            }
            catch (Exception e){
                System.err.println(e.getMessage());
                return false;
            }
        },executor);
    }
}
