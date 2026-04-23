package ui;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import service.AuthorizationService;

public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    private AuthorizationService authorizationService;
    private Runnable onLoginSuccess;
    private UserRepository userRepository;

    @FXML
    public void initialize(){
        hideError();
        passwordField.setOnAction(e->onLogin());
    }

    public void setAuthService(AuthorizationService authService){
        this.authorizationService = authService;
    }
    public void setUserRepository(UserRepository userRepository){this.userRepository = userRepository;}

    public void setOnLoginSuccess(Runnable callback){
        this.onLoginSuccess = callback;
    }

    @FXML
    private void onLogin(){
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        if(username.isEmpty()){
            showError("Please enter your username");
            usernameField.requestFocus();
            return;
        }
        if(password.isEmpty()){
            showError("Please enter your password");
            passwordField.requestFocus();
            return;
        }

        setLoading(true);
        hideError();

        authorizationService.loginAsync(username, password)
                .thenAccept(success -> Platform.runLater(() -> {
                    setLoading(false);
                    if (success) {
                        logger.info("User '{}' logged in successfully", username);
                        openMainScreen();
                    } else {
                        showError("Invalid username or password.");
                        passwordField.clear();
                        passwordField.requestFocus();
                    }
                }))
                .exceptionally(e -> {
                    Platform.runLater(() -> {
                        setLoading(false);
                        showError("Something went wrong. Please try again.");
                        logger.error("Login error", e);
                    });
                    return null;
                });
    }

    private void openMainScreen(){
        if(onLoginSuccess != null){
            onLoginSuccess.run();
        }else{
            logger.warn("onLoginSuccess callback is not set");
        }
    }

    private void showError(String message){
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError(){
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
    private void setLoading(boolean loading){
        loginButton.setDisable(loading);
        loginButton.setText(loading? "Signing in.." : "Sign In");
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
    }

    @FXML
    private void onGoToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/registration.fxml")
            );

            Scene scene = new Scene(loader.load(), 800, 600);

            RegistrationController controller = loader.getController();

            controller.setUserRepository(userRepository);
            controller.setAuthorizationService(authorizationService);
            controller.setOnLoginSuccess(onLoginSuccess);
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("ReserveIt — Register");

        } catch (Exception e) {
            logger.error("Failed to open registration screen", e);
        }
    }



}
