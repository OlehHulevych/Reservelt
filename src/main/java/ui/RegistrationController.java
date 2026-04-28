package ui;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.UserRepository;
import service.AuthorizationService;


public class RegistrationController {
    private Runnable onRegisterSuccess;
    private static final Logger logger = LoggerFactory.getLogger(RegistrationController.class);
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML ComboBox<String> roleCombo;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;
    @FXML private Button registerBtn;

    public AuthorizationService authorizationService;
    private UserRepository userRepository;
    public Runnable onLoginSuccess;


    @FXML
    public void initialize(){
        roleCombo.setItems(FXCollections.observableArrayList("ADMIN", "RECEPTIONIST"));
        hideMessages();
    }

    public void setUserRepository(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    public void setOnRegisterSuccess(Runnable callback){
        this.onRegisterSuccess = callback;
    }
    public void setAuthorizationService(AuthorizationService authorizationService){this.authorizationService = authorizationService;}
    public void setOnLoginSuccess(Runnable onLoginSuccess){this.onLoginSuccess = onLoginSuccess;}
    @FXML
    private void onRegister(){
        if(!validate()) return;
        setLoading(true);
        hideMessages();



        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String role = roleCombo.getValue();
        String password = passwordField.getText().trim();

        userRepository.save(username, password, role, email, phone)
                .thenAccept(result -> Platform.runLater(() -> {
                    setLoading(false);
                    if (result.isPresent()) {
                        showSuccess("Account created! You can now log in.");
                        clearForm();
                        logger.info("User {} registered as {}", username, role);
                    } else {
                        showError("Failed to create account. Username may already exist.");
                    }
                    if (result.isPresent()) {
                        showSuccess("Account created!");
                        clearForm();
                        if (onRegisterSuccess != null) {
                            onRegisterSuccess.run();
                        }
                    }
                }))
                .exceptionally(e -> {
                    Platform.runLater(() -> {
                        setLoading(false);
                        showError("Unexpected error: " + e.getMessage());
                        logger.error("Registration error", e);
                    });
                    return null;
                });
    }

    @FXML
    private void onBackToLogin(){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);
            LoginController loginController = loader.getController();
            loginController.setAuthService(authorizationService);
            loginController.setOnLoginSuccess(onLoginSuccess);
            Stage stage  = (Stage) registerBtn.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Reservelt-login");
        }
        catch (Exception e){
            logger.error("Failed togo back to login");
        }
    }
    private boolean validate(){
        hideMessages();
        if(usernameField.getText().trim().isEmpty()){
            showError("Username is required.");
            return false;
        }
        if(emailField.getText().trim().isEmpty()){
            showError("The password is required");
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            showError("Phone is required.");
            return false;
        }
        if (roleCombo.getValue() == null) {
            showError("Please select a role.");
            return false;
        }
        if (passwordField.getText().isEmpty()) {
            showError("Password is required.");
            return false;
        }
        if (passwordField.getText().length() < 6) {
            showError("Password must be at least 6 characters.");
            return false;
        }
        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            showError("Passwords do not match.");
            return false;
        }

        return true;
    }

    private void clearForm(){
        usernameField.clear();
        emailField.clear();
        phoneField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        roleCombo.setValue("RECEPTIONIST");
    }
    private void showSuccess(String message) {
        successLabel.setText(message);
        successLabel.setVisible(true);
        successLabel.setManaged(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        successLabel.setVisible(false);
        successLabel.setManaged(false);
    }


    private void hideMessages(){
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        successLabel.setVisible(false);
        successLabel.setManaged(false);
    }

    private void setLoading(boolean loading){
        registerBtn.setDisable(loading);
        registerBtn.setText(loading?"Creating...":"Create Account");
    }

}
