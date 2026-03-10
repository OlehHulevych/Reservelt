package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.DatabaseManager;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseManager.initialize();
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 900, 600);
        stage.setTitle("ReserveIt – Hotel Reservation System");
        stage.setScene(scene);
        stage.show();
    }
    @Override
    public void stop (){
        DatabaseManager.close();
    }
    public static void main(String[] args){
        launch(args);
    }
}
