import model.User;
import org.junit.jupiter.api.*;
import repository.UserRepository;
import util.DatabaseManager;
import util.PasswordService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class UserRepositoryTest {
    private static Connection connection;
    private UserRepository _userRepository;

    @BeforeAll
    public static void setUpDB() throws SQLException {
        connection = DatabaseManager.getConnection();
        DatabaseManager.initialize();
    }

    @BeforeEach
    public void setUp() throws SQLException {
        _userRepository = new UserRepository();
        connection.createStatement().executeUpdate("DELETE FROM staff");
        connection.createStatement().executeUpdate("DELETE FROM sqlite_sequence WHERE name='staff'");
    }

    @AfterAll
    public static void closeDB() throws SQLException {
        if (connection != null) connection.close();
    }

    @Test
    void save_shouldReturnUser_whenValidDataProvided() throws Exception {
        Optional<User> result = _userRepository
                .save("john", "password123", "RECEPTIONIST", "john@hotel.com", "123456")
                .get();

        assertTrue(result.isPresent());
        assertEquals("john", result.get().name());
        assertEquals("john@hotel.com", result.get().email());
    }

    @Test
    void save_shouldGenerateId_whenUserSaved() throws Exception {
        Optional<User> result = _userRepository
                .save("john", "password123", "RECEPTIONIST", "john@hotel.com", "123456")
                .get();

        assertTrue(result.isPresent());
        assertTrue(result.get().id() > 0);
    }

    @Test
    void save_shouldGenerateUniqueIds_whenMultipleUsersSaved() throws Exception {
        Optional<User> user1 = _userRepository
                .save("john", "password123", "RECEPTIONIST", "john@hotel.com", "123456")
                .get();
        Optional<User> user2 = _userRepository
                .save("anna", "password456", "ADMIN", "anna@hotel.com", "789012")
                .get();

        assertTrue(user1.isPresent());
        assertTrue(user2.isPresent());
        assertNotEquals(user1.get().id(), user2.get().id());
    }

    @Test
    void save_shouldNotReturnPassword_whenUserSaved() throws Exception {
        Optional<User> result = _userRepository
                .save("john", "password123", "RECEPTIONIST", "john@hotel.com", "123456")
                .get();

        assertTrue(result.isPresent());

        assertNull(PasswordService.hashPassword(result.get().password()));
    }

    @Test
    void save_shouldReturnEmpty_whenUsernameIsNull() throws Exception {
        Optional<User> result = _userRepository
                .save(null, "password123", "RECEPTIONIST", "john@hotel.com", "123456")
                .get();

        assertFalse(result.isPresent());
    }

    @Test
    void save_shouldHashPassword_whenUserSaved() throws Exception {

        _userRepository.save("john", "password123", "RECEPTIONIST",
                "john@hotel.com", "123456").get();

        var rs = connection.createStatement()
                .executeQuery("SELECT password FROM staff WHERE name = 'john'");
        assertTrue(rs.next());
        String storedPassword = rs.getString("password");


        assertNotEquals("password123", storedPassword);
        assertEquals(64, storedPassword.length());
    }

    @Test
    void findByUsername_shouldReturnUser_whenUsernameExists() throws Exception {
        _userRepository.save("john", "password123", "RECEPTIONIST",
                "john@hotel.com", "123456").get();

        Optional<User> result = _userRepository.findByUsername("john").get();

        assertTrue(result.isPresent());
        assertEquals("john", result.get().name());
        assertEquals("john@hotel.com", result.get().email());
        assertEquals("123456", result.get().phone());
        assertEquals("RECEPTIONIST", result.get().role());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameNotFound() throws Exception {
        Optional<User> result = _userRepository.findByUsername("nonexistent").get();

        assertTrue(result == null || result.isEmpty());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameIsNull() throws Exception {
        Optional<User> result = _userRepository.findByUsername(null).get();

        assertFalse(result != null && result.isPresent());
    }

    @Test
    void findByUsername_shouldReturnCorrectUser_whenMultipleUsersExist() throws Exception {
        _userRepository.save("john", "pass1", "RECEPTIONIST",
                "john@hotel.com", "111").get();
        _userRepository.save("anna", "pass2", "ADMIN",
                "anna@hotel.com", "222").get();

        Optional<User> result = _userRepository.findByUsername("anna").get();

        assertTrue(result.isPresent());
        assertEquals("anna", result.get().name());
        assertEquals("anna@hotel.com", result.get().email());
        assertEquals("ADMIN", result.get().role());
    }

    @Test
    void findByUsername_shouldBeCaseSensitive() throws Exception {
        _userRepository.save("john", "password123", "RECEPTIONIST",
                "john@hotel.com", "123456").get();

        Optional<User> result = _userRepository.findByUsername("JOHN").get();

        assertTrue(result == null || result.isEmpty());
    }

    @Test
    void findAll_shouldReturnEmptyList_whenNoUsers() throws Exception {
        List<User> result = _userRepository.findAll().get();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_shouldReturnAllUsers() throws Exception {
        _userRepository.save("john", "pass1", "RECEPTIONIST",
                "john@hotel.com", "111").get();
        _userRepository.save("anna", "pass2", "ADMIN",
                "anna@hotel.com", "222").get();
        _userRepository.save("bob", "pass3", "RECEPTIONIST",
                "bob@hotel.com", "333").get();

        List<User> result = _userRepository.findAll().get();
        assertEquals(3, result.size());
    }

    @Test
    void findAll_shouldReturnCorrectData() throws Exception {
        _userRepository.save("john", "pass1", "RECEPTIONIST",
                "john@hotel.com", "123456").get();
        List<User> result = _userRepository.findAll().get();

        assertEquals(1, result.size());
        assertEquals("john", result.get(0).name());
        assertEquals("john@hotel.com", result.get(0).email());
        assertEquals("123456", result.get(0).phone());
        assertEquals("RECEPTIONIST", result.get(0).role());
    }

    @Test
    void findAll_shouldNotReturnPasswords() throws Exception {
        _userRepository.save("john", "password123", "RECEPTIONIST",
                "john@hotel.com", "123456").get();


        List<User> result = _userRepository.findAll().get();

        assertNull(result.get(0).password());
    }

    @Test
    void findAll_shouldReturnUniqueUsers() throws Exception {
        _userRepository.save("john", "pass1", "RECEPTIONIST",
                "john@hotel.com", "111").get();
        _userRepository.save("anna", "pass2", "ADMIN",
                "anna@hotel.com", "222").get();
        List<User> result = _userRepository.findAll().get();
        long uniqueIds = result.stream()
                .map(User::id)
                .distinct()
                .count();
        assertEquals(result.size(), uniqueIds);
    }


    @Test
    void delete_shouldReturnTrue_whenUserExists() throws Exception {
        _userRepository.save("john", "password123", "RECEPTIONIST",
                "john@hotel.com", "123456").get();
        int realId = _userRepository.findAll().get().get(0).id();
        Boolean result = _userRepository.delete(realId).get();
        assertTrue(result);
    }

    @Test
    void delete_shouldRemoveUserFromDatabase() throws Exception {
        _userRepository.save("john", "password123", "RECEPTIONIST",
                "john@hotel.com", "123456").get();
        int realId = _userRepository.findAll().get().get(0).id();
        _userRepository.delete(realId).get();
        Optional<User> found = _userRepository.findById(realId).get();
        assertTrue(found == null || found.isEmpty());
    }

    @Test
    void delete_shouldReturnFalse_whenUserNotFound() throws Exception {
        Boolean result = _userRepository.delete(999).get();
        assertFalse(result);
    }

    @Test
    void delete_shouldNotDeleteOtherUsers() throws Exception {
        _userRepository.save("john", "pass1", "RECEPTIONIST",
                "john@hotel.com", "111").get();
        _userRepository.save("anna", "pass2", "ADMIN",
                "anna@hotel.com", "222").get();

        List<User> all = _userRepository.findAll().get();
        int johnId = all.get(0).id();
        _userRepository.delete(johnId).get();
        List<User> remaining = _userRepository.findAll().get();
        assertEquals(1, remaining.size());
        assertEquals("anna", remaining.get(0).name());
    }
}

