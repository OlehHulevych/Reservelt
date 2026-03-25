package Interfaces;

import model.Guest;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

// Interfaces/IGuestRepository.java
public interface IGuestRepository {


    CompletableFuture<Optional<Guest>> save(Guest guest);


    CompletableFuture<Optional<Guest>> findById(int id);


    CompletableFuture<List<Guest>> findByName(String name);


    CompletableFuture<List<Guest>> findAll();


    CompletableFuture<Boolean> update(Guest guest);


    CompletableFuture<Boolean> delete(int id);
}
