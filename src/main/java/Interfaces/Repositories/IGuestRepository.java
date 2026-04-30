package Interfaces.Repositories;

import Requests.GuestRequest;
import model.Guest;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

// Interfaces/IGuestRepository.java
public interface IGuestRepository {


    CompletableFuture<Boolean> save(GuestRequest guest);


    CompletableFuture<Optional<Guest>> findById(int id);


    CompletableFuture<Optional<Guest>> findByName(String name);


    CompletableFuture<List<Guest>> findAll();


    CompletableFuture<Boolean> delete(int id);
}
