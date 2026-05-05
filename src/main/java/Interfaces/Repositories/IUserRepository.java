package Interfaces.Repositories;

import DTOs.StaffDTO;
import model.Staff;
import model.User;

import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

// Interfaces/IUserRepository.java
public interface IUserRepository {


    public CompletableFuture<Optional<StaffDTO>> save(String username, String password, String role, String email, String phone) throws NoSuchAlgorithmException;


    public CompletableFuture<Optional<Staff>> findByUsername(String username);


    public CompletableFuture<Optional<StaffDTO>> findById(int id);


    public CompletableFuture<List<StaffDTO>> findAll();


    public CompletableFuture<Boolean> delete(int id);
}