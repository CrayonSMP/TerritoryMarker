package space.qouve.services;

import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseExecutor {
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor(r -> new Thread(r, "TerritoryMarker-DB"));
    private final Logger logger;

    public DatabaseExecutor(Logger logger) {
        this.logger = logger;
    }

    public void run(String action, SqlTask task) {
        executor.execute(() -> {
            try {
                task.run();
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Database error: " + action, e);
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                logger.severe("Database tasks did not finish in time!");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @FunctionalInterface
    public interface SqlTask {
        void run() throws SQLException;
    }
}