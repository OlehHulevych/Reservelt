package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.GuestRepository;
import repository.ReservationRepository;
import repository.RoomRepository;
import repository.UserRepository;
import service.AuthorizationService;
import service.GuestService;
import service.ReservationService;
import service.RoomService;
import ui.LoginController;
import ui.MainController;
import util.ClockService;
import util.HibernateUtil;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        HibernateUtil.getSessionFactory();

        RoomRepository        roomRepo = new RoomRepository();
        ReservationRepository resRepo  = new ReservationRepository();
        UserRepository        userRepo = new UserRepository();
        GuestRepository       guestRepo = new GuestRepository();

        RoomService          roomService          = new RoomService(roomRepo);
        ReservationService   reservationService   = new ReservationService(resRepo);
        AuthorizationService authorizationService = new AuthorizationService(userRepo);
        GuestService        guestService          = new GuestService(guestRepo);
        guestService.setReservationService(reservationService);
        roomService.setReservationService(reservationService);
        ClockService         clockService         = new ClockService();
        createDefaultAdminIfNeeded(userRepo);
        FXMLLoader loginLoader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
        );
        Scene loginScene = new Scene(loginLoader.load(), 800, 600);

        LoginController loginController = loginLoader.getController();

        loginController.setAuthService(authorizationService);
        loginController.setOnLoginSuccess(() -> {
            try {
                FXMLLoader mainLoader = new FXMLLoader(
                        getClass().getResource("/fxml/main.fxml")
                );
                Scene mainScene = new Scene(mainLoader.load(), 1200, 750);

                MainController mainController = mainLoader.getController();
                mainController.setRoomService(roomService);
                mainController.setReservationService(reservationService);
                mainController.setAuthService(authorizationService);
                mainController.setClockService(clockService);
                mainController.setGuestService(guestService);
                mainController.setUserRepo(userRepo);


                stage.setScene(mainScene);
                stage.setTitle("ReserveIt");
                stage.show();

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        stage.setTitle("ReserveIt — Login");
        stage.setScene(loginScene);
        stage.show();
    }

    private void createDefaultAdminIfNeeded(UserRepository userRepo) {
        userRepo.findByUsername("admin").thenAccept(existing -> {
            if (existing.isEmpty()) {
                userRepo.save("admin", "admin123", "ADMIN", "admin@hotel.cz", "+420000000000")
                        .thenAccept(result -> {
                            if (result.isPresent()) {
                                System.out.println("Default admin created — username: admin, password: admin123");
                            }
                        });
            } else {
                System.out.println("Admin user already exists");
            }
        });
    }

    @Override
    public void stop() {
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}