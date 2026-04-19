package service;


import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import util.PasswordService;

import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;

public class AuthorizationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthorizationService.class);
    private final UserRepository userRepository;
    private  User loggedInUser = null;

    public User getLoggedInUser(){
        return  loggedInUser;
    }

    public AuthorizationService() throws SQLException {
        this.userRepository = new UserRepository();
    }

    public  CompletableFuture<Boolean> loginAsync(String username, String password){
        if(username==null || username.isBlank()){
            logger.warn("Login failed - username is empty");
            return CompletableFuture.completedFuture(false);
        }
        if(password ==null || password.isBlank()){
            logger.warn("Login failed - password is empty");
            return CompletableFuture.completedFuture(false);
        }

        return userRepository.findByUsername(username).thenApply(optUser->{
            if(optUser.isEmpty()){
                logger.warn("The user is not found");
                return false;
            }
            User user = optUser.get();
            try{
                Boolean verifiedPassword = PasswordService.verifyPassword(password,user.passwordHash());
                if(verifiedPassword){
                    logger.error("The password is wrong");
                    return false;
                }
                this.loggedInUser = user;
                logger.info("User '{}' logged is as {} ", username, user.role());
                return true;
            }
            catch (Exception e){
                logger.error("Something went wrong during authorization {}",e);
                return false;
            }


        });
    }

    public  void logout(){
        if(loggedInUser!=null){
            logger.info("The user {} logged out ", loggedInUser.username());
        }
        loggedInUser = null;
    }
}
