package util;

import javafx.application.Platform;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class ClockService {

    private static final Logger logger = LoggerFactory.getLogger(ClockService.class);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  |  HH:mm:ss");

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "clock-thread");
                t.setDaemon(true); // dies when app closes
                return t;
            });

    private ScheduledFuture<?> task;


    public void start(Label label) {
        if (label == null) {
            logger.warn("Cannot start clock — label is null");
            return;
        }

        Platform.runLater(() ->
                label.setText(LocalDateTime.now().format(FORMATTER))
        );

        // then update every second
        task = scheduler.scheduleAtFixedRate(() ->
                        Platform.runLater(() ->
                                label.setText(LocalDateTime.now().format(FORMATTER))
                        ),
                1, 1, TimeUnit.SECONDS
        );

        logger.info("Clock service started");
    }


    public void stop() {
        if (task != null && !task.isCancelled()) {
            task.cancel(false);
            logger.info("Clock service stopped");
        }
    }


    public void shutdown() {
        stop();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        logger.info("Clock service shutdown");
    }
}