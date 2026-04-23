package ui;

import javafx.fxml.FXML;
import Requests.GuestRequest;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.GuestService;

public class GuestController {
    private static final Logger logger = LoggerFactory.getLogger(GuestController.class);

    @FXML
    private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Label     errorLabel;
    @FXML private Button    saveBtn;

    private GuestService guestService;
    private Stage        stage;

    @FXML
    public void initialize(){
        hideError();
    }

    public void setGuestService(GuestService guestService){
        this.guestService = guestService;
    }

    public void setStage(Stage stage){
        this.stage = stage;
    }

    @FXML
    public void onSave(){
        if(!validate()) return;
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        setLoading(true);
        hideError();

        GuestRequest request = new GuestRequest(name, email, phone);
        guestService.addGuest(request);
        Platform.runLater(this::closeDialog);
    }

    @FXML
    public void onCancel(){
        closeDialog();
    }

    private boolean validate(){
        if(nameField.getText().trim().isEmpty()){
            showError("name is required");
            return false;
        }
        if(emailField.getText().trim().isEmpty()){
            showError("email is required");
            return false;
        }
        if(phoneField.getText().trim().isEmpty()){
            showError("phone is required");
            return false;
        }
        return true;
    }

    private void showError(String message){
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
    private void hideError(){
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void setLoading(boolean loading){
        saveBtn.setDisable(loading);
        saveBtn.setText(loading?"Adding...":"Add guest");
    }

    private void closeDialog(){
        if(stage!=null) stage.close();
    }

}
