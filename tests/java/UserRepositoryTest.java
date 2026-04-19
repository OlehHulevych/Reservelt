import DTOs.StaffDTO;
import model.User;
import enums.Role;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import repository.UserRepository;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class UserRepositoryTest {

    private static UserRepository userRepository;

    @BeforeAll
    static void setup() throws Exception {
        HibernateUtil.getSessionFactory();
        userRepository = new UserRepository();
    }

    @BeforeEach
    void cleanup() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            tx.commit();
        }
    }

    @AfterAll
    static void teardown() {
        HibernateUtil.shutdown();
    }



    private Optional<StaffDTO> saveUser(String username) throws Exception {
        return userRepository.save(username, "password123", "Receptionist", username + "@hotel.cz", "+420123456789").get();
    }

    private int getIdByUsername(String username) throws Exception {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User user = session.createQuery(
                            "FROM User WHERE username = :username", User.class)
                    .setParameter("username", username)
                    .uniqueResult();
            return user != null ? user.id() : -1;
        }
    }



    @Test
    void save_shouldReturnNonEmpty_whenDataIsValid() throws Exception {
        Optional<StaffDTO> result = saveUser("jan.novak");
        assertTrue(result.isPresent());
    }

    @Test
    void save_shouldPersistUser_whenDataIsValid() throws Exception {
        saveUser("jan.novak");
        List<StaffDTO> all = userRepository.findAll().get();
        assertEquals(1, all.size());
    }

    @Test
    void save_shouldPersistCorrectUsername() throws Exception {
        saveUser("jan.novak");
        List<StaffDTO> all = userRepository.findAll().get();
        assertEquals("jan.novak", all.get(0).username());
    }

    @Test
    void save_shouldPersistCorrectEmail() throws Exception {
        saveUser("jan.novak");
        List<StaffDTO> all = userRepository.findAll().get();
        assertEquals("jan.novak@hotel.cz", all.get(0).email());
    }

    @Test
    void save_shouldPersistCorrectPhone() throws Exception {
        saveUser("jan.novak");
        List<StaffDTO> all = userRepository.findAll().get();
        assertEquals("+420123456789", all.get(0).phone());
    }

    @Test
    void save_shouldHashPassword_notStoreAsPlainText() throws Exception {
        saveUser("jan.novak");
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User user = session.createQuery(
                            "FROM User WHERE username = :username", User.class)
                    .setParameter("username", "jan.novak")
                    .uniqueResult();
            assertNotNull(user);
            assertNotEquals("password123", user.passwordHash());
        }
    }

    @Test
    void save_shouldReturnEmpty_whenUsernameIsNull() throws Exception {
        Optional<StaffDTO> result = userRepository.save(null, "password123", "RECEPTIONIST", "email@hotel.cz", "+420123456789").get();
        assertTrue(result.isEmpty());
    }

    @Test
    void save_shouldReturnEmpty_whenPasswordIsNull() throws Exception {
        Optional<StaffDTO> result = userRepository.save("jan.novak", null, "RECEPTIONIST", "email@hotel.cz", "+420123456789").get();
        assertTrue(result.isEmpty());
    }

    @Test
    void save_shouldReturnEmpty_whenUsernameIsDuplicate() throws Exception {
        saveUser("jan.novak");
        Optional<StaffDTO> result = saveUser("jan.novak");
        assertTrue(result.isEmpty());
    }

    @Test
    void save_shouldPersistMultipleUsers() throws Exception {
        saveUser("user1");
        saveUser("user2");
        saveUser("user3");
        assertEquals(3, userRepository.findAll().get().size());
    }


    @Test
    void findByUsername_shouldReturnUser_whenExists() throws Exception {
        saveUser("jan.novak");
        Optional<StaffDTO> result = userRepository.findByUsername("jan.novak").get();
        assertTrue(result.isPresent());
    }

    @Test
    void findByUsername_shouldReturnCorrectUsername() throws Exception {
        saveUser("jan.novak");
        StaffDTO dto = userRepository.findByUsername("jan.novak").get().orElseThrow();
        assertEquals("jan.novak", dto.username());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenNotFound() throws Exception {
        Optional<StaffDTO> result = userRepository.findByUsername("nonexistent").get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameIsNull() throws Exception {
        Optional<StaffDTO> result = userRepository.findByUsername(null).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameIsBlank() throws Exception {
        Optional<StaffDTO> result = userRepository.findByUsername("   ").get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findByUsername_shouldReturnEmpty_whenUsernameIsEmpty() throws Exception {
        Optional<StaffDTO> result = userRepository.findByUsername("").get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findByUsername_shouldReturnCorrectUser_whenMultipleExist() throws Exception {
        saveUser("user1");
        saveUser("user2");
        Optional<StaffDTO> result = userRepository.findByUsername("user2").get();
        assertTrue(result.isPresent());
        assertEquals("user2", result.get().username());
    }



    @Test
    void findById_shouldReturnUser_whenExists() throws Exception {
        saveUser("jan.novak");
        int id = getIdByUsername("jan.novak");
        Optional<StaffDTO> result = userRepository.findById(id).get();
        assertTrue(result.isPresent());
    }

    @Test
    void findById_shouldReturnCorrectUsername() throws Exception {
        saveUser("jan.novak");
        int id = getIdByUsername("jan.novak");
        StaffDTO dto = userRepository.findById(id).get().orElseThrow();
        assertEquals("jan.novak", dto.username());
    }

    @Test
    void findById_shouldReturnEmpty_whenNotFound() throws Exception {
        Optional<StaffDTO> result = userRepository.findById(99999).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_shouldReturnEmpty_whenIdIsZero() throws Exception {
        Optional<StaffDTO> result = userRepository.findById(0).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_shouldReturnEmpty_whenIdIsNegative() throws Exception {
        Optional<StaffDTO> result = userRepository.findById(-1).get();
        assertTrue(result.isEmpty());
    }

    @Test
    void findById_shouldReturnCorrectUser_whenMultipleExist() throws Exception {
        saveUser("user1");
        saveUser("user2");
        int id = getIdByUsername("user2");
        StaffDTO dto = userRepository.findById(id).get().orElseThrow();
        assertEquals("user2", dto.username());
    }

    // ══════════════════════════════════════════════════════════
    // FIND ALL
    // ══════════════════════════════════════════════════════════

    @Test
    void findAll_shouldReturnEmptyList_whenNoUsers() throws Exception {
        List<StaffDTO> result = userRepository.findAll().get();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_shouldReturnAllUsers() throws Exception {
        saveUser("user1");
        saveUser("user2");
        assertEquals(2, userRepository.findAll().get().size());
    }

    @Test
    void findAll_shouldReturnCorrectUsernames() throws Exception {
        saveUser("user1");
        saveUser("user2");
        List<String> usernames = userRepository.findAll().get()
                .stream()
                .map(StaffDTO::username)
                .toList();
        assertTrue(usernames.contains("user1"));
        assertTrue(usernames.contains("user2"));
    }

    @Test
    void findAll_shouldReturnCorrectEmails() throws Exception {
        saveUser("user1");
        List<StaffDTO> all = userRepository.findAll().get();
        assertEquals("user1@hotel.cz", all.get(0).email());
    }



    @Test
    void delete_shouldReturnTrue_whenUserExists() throws Exception {
        saveUser("jan.novak");
        int id = getIdByUsername("jan.novak");
        boolean result = userRepository.delete(id).get();
        assertTrue(result);
    }

    @Test
    void delete_shouldRemoveUser_whenExists() throws Exception {
        saveUser("jan.novak");
        int id = getIdByUsername("jan.novak");
        userRepository.delete(id).get();
        assertTrue(userRepository.findAll().get().isEmpty());
    }

    @Test
    void delete_shouldReturnFalse_whenUserNotFound() throws Exception {
        boolean result = userRepository.delete(99999).get();
        assertFalse(result);
    }

    @Test
    void delete_shouldReturnFalse_whenIdIsZero() throws Exception {
        boolean result = userRepository.delete(0).get();
        assertFalse(result);
    }

    @Test
    void delete_shouldReturnFalse_whenIdIsNegative() throws Exception {
        boolean result = userRepository.delete(-1).get();
        assertFalse(result);
    }

    @Test
    void delete_shouldNotDeleteOtherUsers() throws Exception {
        saveUser("user1");
        saveUser("user2");
        int id = getIdByUsername("user1");
        userRepository.delete(id).get();
        List<StaffDTO> remaining = userRepository.findAll().get();
        assertEquals(1, remaining.size());
        assertEquals("user2", remaining.get(0).username());
    }

    @Test
    void delete_shouldMakeUserUnfindable_afterDeletion() throws Exception {
        saveUser("jan.novak");
        int id = getIdByUsername("jan.novak");
        userRepository.delete(id).get();
        Optional<StaffDTO> result = userRepository.findById(id).get();
        assertTrue(result.isEmpty());
    }
}