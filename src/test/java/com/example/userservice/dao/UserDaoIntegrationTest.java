package com.example.userservice.dao;

import com.example.userservice.entity.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class UserDaoIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("user_service_test")
                    .withUsername("test")
                    .withPassword("test");

    private static SessionFactory sessionFactory;
    private static UserDao userDao;

    @BeforeAll
    static void setUp() {
        Configuration configuration = new Configuration()
                .addAnnotatedClass(User.class);

        configuration.setProperty(
                "hibernate.connection.driver_class",
                "org.postgresql.Driver"
        );
        configuration.setProperty(
                "hibernate.connection.url",
                postgres.getJdbcUrl()
        );
        configuration.setProperty(
                "hibernate.connection.username",
                postgres.getUsername()
        );
        configuration.setProperty(
                "hibernate.connection.password",
                postgres.getPassword()
        );
        configuration.setProperty(
                "hibernate.dialect",
                "org.hibernate.dialect.PostgreSQLDialect"
        );
        configuration.setProperty(
                "hibernate.hbm2ddl.auto",
                "create-drop"
        );

        sessionFactory = configuration.buildSessionFactory();
        userDao = new UserDao(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void cleanDatabase() {
        try (var session = sessionFactory.openSession()) {
            var transaction = session.beginTransaction();

            session.createMutationQuery("DELETE FROM User")
                    .executeUpdate();

            transaction.commit();
        }
    }

    @Test
    void create_shouldSaveUser() {
        User user = new User(
                "Alex",
                "alex@example.com",
                25
        );

        userDao.create(user);

        assertNotNull(user.getId());

        User savedUser = userDao.findById(user.getId());

        assertNotNull(savedUser);
        assertEquals("Alex", savedUser.getName());
        assertEquals("alex@example.com", savedUser.getEmail());
        assertEquals(25, savedUser.getAge());
    }

    @Test
    void findById_shouldReturnNull_whenUserDoesNotExist() {
        User user = userDao.findById(-1L);

        assertNull(user);
    }

    @Test
    void findById_shouldReturnUser_whenUserExists() {
        User user = new User(
                "Alex",
                "alex@example.com",
                25
        );

        userDao.create(user);

        User foundUser = userDao.findById(user.getId());

        assertNotNull(foundUser);
        assertEquals(user.getId(), foundUser.getId());
        assertEquals("Alex", foundUser.getName());
    }

    @Test
    void findAll_shouldReturnAllUsers() {
        User firstUser = new User(
                "Alex",
                "alex@example.com",
                25
        );

        User secondUser = new User(
                "John",
                "john@example.com",
                30
        );

        userDao.create(firstUser);
        userDao.create(secondUser);

        var users = userDao.findAll();

        assertEquals(2, users.size());
        assertTrue(users.stream()
                .anyMatch(user -> user.getEmail().equals("alex@example.com")));
        assertTrue(users.stream()
                .anyMatch(user -> user.getEmail().equals("john@example.com")));
    }

    @Test
    void update_shouldModifyUser_whenUserExists() {
        User user = new User(
                "Alex",
                "alex@example.com",
                25
        );

        userDao.create(user);

        boolean updated = userDao.update(
                user.getId(),
                "Alexander",
                "alexander@example.com",
                26
        );

        assertTrue(updated);

        User updatedUser = userDao.findById(user.getId());

        assertNotNull(updatedUser);
        assertEquals("Alexander", updatedUser.getName());
        assertEquals("alexander@example.com", updatedUser.getEmail());
        assertEquals(26, updatedUser.getAge());
    }

    @Test
    void delete_shouldRemoveUser_whenUserExists() {
        User user = new User(
                "Alex",
                "alex@example.com",
                25
        );

        userDao.create(user);

        boolean deleted = userDao.delete(user.getId());

        assertTrue(deleted);

        User deletedUser = userDao.findById(user.getId());

        assertNull(deletedUser);
    }

    @Test
    void update_shouldReturnFalse_whenUserDoesNotExist() {
        boolean updated = userDao.update(
                -1L,
                "Alex",
                "alex@example.com",
                25
        );

        assertFalse(updated);
    }

    @Test
    void delete_shouldReturnFalse_whenUserDoesNotExist() {
        boolean deleted = userDao.delete(-1L);

        assertFalse(deleted);
    }
}