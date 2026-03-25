package repository;

import Interfaces.IUserRepository;
import model.User;
import util.DatabaseManager;
import util.PasswordService;

import javax.swing.text.html.Option;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class UserRepository implements IUserRepository {
    public Connection _connection;


    public UserRepository() throws SQLException {
        _connection = DatabaseManager.getConnection();

    }
    @Override
    public CompletableFuture<Optional<User>> save(String username, String password, String role, String email, String phone)  {
       return CompletableFuture.supplyAsync(()->{
           try{
               String sqlRow = "INSERT INTO staff(name,role,password,email,phone) VALUES(?, ?, ?, ?, ?)";
               String hashedPassword = PasswordService.hashPassword(password);
               try (PreparedStatement statement = _connection.prepareStatement(sqlRow, Statement.RETURN_GENERATED_KEYS)) {
                   statement.setString(1, username);
                   statement.setString(2, role);
                   statement.setString(3, hashedPassword);
                   statement.setString(4, email);
                   statement.setString(5,phone);
                   statement.executeUpdate();
                   ResultSet keys = statement.getGeneratedKeys();
                   if(!keys.next()){
                       return Optional.empty();
                   }
                   int generatedId = keys.getInt(1);
                   if(generatedId==0){
                       System.err.println("Failed to create new user");
                       return Optional.empty();
                   }
                   return Optional.of(new User(generatedId,username,email,null,phone,role));
               }

           }
           catch (Exception e){
               System.err.println(e.getMessage());
               return Optional.empty();
           }


       });


    }

    @Override
    public CompletableFuture<Optional<User>> findByUsername(String username) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(username==null){
                    throw new Exception("username is blank or emptly");
                }
                String sqlRow = "SELECT id AS user_id, name AS user_name," +
                        "email AS user_email," +
                        "phone AS user_phone," +
                        "role AS user_role FROM staff WHERE name = ?";
                try(PreparedStatement statement = DatabaseManager.getConnection().prepareStatement(sqlRow)){
                    statement.setString(1,username);
                    ResultSet resultSet = statement.executeQuery();
                    User user = null;
                    while(resultSet.next()){
                        int userId = resultSet.getInt("user_id");
                        if(userId != 0){
                            String name = resultSet.getString("user_name");
                            String email = resultSet.getString("user_email");
                            String phone = resultSet.getString("user_phone");
                            String role = resultSet.getString("user_role");
                            user = new User(userId,name,email,null,phone,role);
                        }
                    }
                    if(user==null){
                        System.err.println("The user is not found");
                        return Optional.empty();
                    }
                    return Optional.of(user);
                }
            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return Optional.empty();

        });
    }


    @Override
    public CompletableFuture<Optional<User>> findById(int id) {
        return CompletableFuture.supplyAsync(()->{
            try{
                if(id==0){
                    throw new Exception("id is blank or emptly");
                }
                String sqlRow = "SELECT id AS user_id, name AS user_name," +
                        "email AS user_email," +
                        "phone AS user_phone," +
                        "role AS user_role FROM staff WHERE id = ?";
                try(PreparedStatement statement = DatabaseManager.getConnection().prepareStatement(sqlRow)){
                    statement.setInt(1,id);
                    ResultSet resultSet = statement.executeQuery();
                    User user = null;
                    while(resultSet.next()){
                        int userId = resultSet.getInt("user_id");
                        if(userId != 0){
                            String name = resultSet.getString("user_name");
                            String email = resultSet.getString("user_email");
                            String phone = resultSet.getString("user_phone");
                            String role = resultSet.getString("user_role");
                            user = new User(userId,name,email,null,phone,role);
                        }
                    }
                    if(user==null){
                        System.err.println("The user is not found");
                        return Optional.empty();
                    }
                    return Optional.of(user);
                }
            }
            catch (Exception e){
                System.err.println(e.getMessage());
            }
            return Optional.empty();

        });
    }

    @Override
    public CompletableFuture<List<User>> findAll() {
        return CompletableFuture.supplyAsync(()->{
            String sqlRow = "SELECT id AS user_id ,name AS user_name, email AS user_email, phone AS user_phone, role AS user_role FROM staff";
            try(PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sqlRow)) {
                ResultSet resultSet = stmt.executeQuery();
                Map<Integer, User> users = new LinkedHashMap<>();
                while(resultSet.next()){
                    int userId = resultSet.getInt("user_id");
                    if(!users.containsKey(userId)){
                        users.put(userId, new User(userId, resultSet.getString("user_name"),
                                resultSet.getString("user_email"),
                                null, resultSet.getString("user_phone"),
                                resultSet.getString("user_role")));
                    }
                }
                return new ArrayList<>(users.values());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public CompletableFuture<Boolean> delete(int id) {
        return CompletableFuture.supplyAsync(()->{
            if(id<=0){
                System.err.println("Id is empty or invalid");
            }
            String sqlRow = "DELETE FROM staff WHERE id = ?";
            try(PreparedStatement statement = DatabaseManager.getConnection().prepareStatement(sqlRow)){
                statement.setInt(1,id);
                int affectedRows = statement.executeUpdate();
                if(affectedRows<1){
                    System.err.println("Failed to delete user");
                    return false;
                }
                return true;

            }
            catch (Exception e){
                System.err.println(e.getMessage());
                return false;
            }
        });
    }
}
