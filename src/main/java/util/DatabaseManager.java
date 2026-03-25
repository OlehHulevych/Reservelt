package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String URL = "jdbc:sqlite:hotel.db";
    private static Connection connection;


    public static Connection getConnection() throws SQLException {
        if(connection==null || connection.isClosed()){
            connection = DriverManager.getConnection(URL);
            logger.info("Connected  to SQLite database at hotel.db");
        }
        return connection;
    }

    public static void initialize () throws SQLException {
        String createRooms = """
                CREATE TABLE IF NOT EXISTS rooms(
                   id INTEGER PRIMARY KEY AUTOINCREMENT,
                   number TEXT NOT NULL,
                   type TEXT NOT NULL,
                   capacity INTEGER NOT NULL,
                   price REAL NOT NULL
                );
                """;
        String createRoomPhotos = """
                 CREATE TABLE IF NOT EXISTS roomPhotos(
                   id INTEGER PRIMARY KEY AUTOINCREMENT,
                   path TEXT NOT NULL,
                   room_id INTEGER NOT NULL,
                   is_main TEXT NOT NULL,
                   FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
                 );
                """;
        String createGuests = """
                CREATE TABLE IF NOT EXISTS guests(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT NOT NULL,
                    phone TEXT NOT NULL
                );
                """;
        String createStaff = """
                CREATE TABLE IF NOT EXISTS staff(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    role TEXT NOT NULL,
                    password TEXT NOT NULL,
                    email TEXT NOT NULL,
                    phone TEXT NOT NULL
                );
                """;
        String createReservations = """
                CREATE TABLE IF NOT EXISTS reservations(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    guest_id INTEGER NOT NULL,
                    room_id INTEGER NOT NULL,
                    check_int TEXT NOT NULL,
                    check_out TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING',
                    FOREIGN KEY (guest_id) REFERENCES guests(id),
                    FOREIGN KEY (room_id) REFERENCES rooms(id)
                );
                """;
                try(Statement stmt = getConnection().createStatement()){
                    stmt.executeUpdate(createRooms);
                    stmt.executeUpdate(createStaff);
                    stmt.executeUpdate(createGuests);
                    stmt.executeUpdate(createReservations);
                    stmt.executeUpdate(createRoomPhotos);
                    logger.info("Database tables initialized successfully");
                }
                catch (SQLException e){
                    logger.error("Failed to initialize database tables", e);
                    throw new RuntimeException("Database initialization failed");
                }
    }
    public static void close(){
        try{
        if(connection!=null && !connection.isClosed()){
            connection.close();
            logger.info("Database is closed");
        }
        } catch (SQLException e) {
            logger.error("Failed to close database connection");
            throw new RuntimeException(e);
        }
    }
}
