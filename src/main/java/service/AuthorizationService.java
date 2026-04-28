package service;


import enums.Role;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import util.PasswordService;

import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;

public class AuthorizationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthorizationService.class);
    private final UserRepository userRepository;
    private  User loggedInUser = null;

    public User getLoggedInUser(){
        return  loggedInUser;
    }

    public AuthorizationService(UserRepository userRepository) throws SQLException {
        this.userRepository = userRepository;
    }

    public CompletableFuture<Boolean> loginAsync(String username, String password) {
        if (username == null || username.isBlank()) {
            return CompletableFuture.completedFuture(false);
        }
        if (password == null || password.isBlank()) {
            return CompletableFuture.completedFuture(false);
        }

        return userRepository.findByUsername(username)  // ✅ returns Optional<User>
                .thenApply(optUser -> {
                    if (optUser.isEmpty()) {
                        logger.warn("User '{}' not found", username);
                        return false;
                    }

                    User user = optUser.get();  // ✅ User not StaffDTO — has passwordHash()

                    boolean verified = false;
                    try {
                        verified = PasswordService.verifyPassword(password, user.passwordHash());
                    } catch (NoSuchAlgorithmException e) {
                        throw new RuntimeException(e);
                    }
                    if (!verified) {
                        logger.warn("Wrong password for '{}'", username);
                        return false;
                    }

                    this.loggedInUser = user;
                    logger.info("User '{}' logged in as {}", username, user.role());
                    return true;
                })
                .exceptionally(e -> {
                    logger.error("Login error", e);
                    return false;
                });
    }

    public boolean isAdmin(){
        return loggedInUser !=null && loggedInUser.role() == Role.ADMIN;
    }

    public  void logout(){
        if(loggedInUser!=null){
            logger.info("The user {} logged out ", loggedInUser.username());
        }
        loggedInUser = null;
    }
}
