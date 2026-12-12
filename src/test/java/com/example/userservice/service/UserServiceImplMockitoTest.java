package com.example.userservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.userservice.entity.User;
import java.util.List;
import com.example.userservice.repository.UserRepository;
import jakarta.validation.Validator;
import java.util.Optional;
import java.util.Set;
import com.example.userservice.exception.UserNotFoundException;
import com.example.userservice.exception.DuplicateEmailException;
import com.example.userservice.kafka.UserEventProducer;
import com.example.userservice.event.UserEvent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.argThat;

@ExtendWith(MockitoExtension.class)
class UserServiceImplMockitoTest {
    @Mock
    private UserEventProducer userEventProducer;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Validator validator;

    @InjectMocks
    private UserServiceImpl userServiceImpl;

    private void mockValidUser() {
        when(validator.validate(any(User.class)))
                .thenReturn(Set.of());
    }

    @Test
    void deleteUser_shouldDeleteUser_whenUserExists() {
        User user = new User();
        user.setId(1L);
        user.setEmail("ivan@example.com");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userServiceImpl.deleteUser(1L);

        verify(userRepository).delete(user);

        verify(userEventProducer).sendUserEvent(
                argThat(event ->
                        event.eventId() != null
                                && event.email().equals("ivan@example.com")
                                && event.operation() == UserEvent.Operation.DELETED
                )
        );
    }

    @Test
    void deleteUser_shouldThrowException_whenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userServiceImpl.deleteUser(1L)
        );

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {
        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userServiceImpl.getUserById(1L);

        assertEquals(1L, result.getId());
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_shouldThrowException_whenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userServiceImpl.getUserById(1L)
        );

        verify(userRepository).findById(1L);
    }

    @Test
    void getAllUsers_shouldReturnUsers_whenUsersExist() {
        List<User> users = List.of(
                new User(),
                new User()
        );

        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userServiceImpl.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void updateUser_shouldUpdateUser_whenUserExists() {
        mockValidUser();

        User user = new User(
                "Ivan",
                "ivan@example.com",
                25
        );
        user.setId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(userRepository.save(user))
                .thenReturn(user);

        User result = userServiceImpl.updateUser(
                1L,
                "Ivan Updated",
                "ivan@example.com",
                26
        );

        assertEquals("Ivan Updated", result.getName());
        assertEquals(26, result.getAge());

        verify(userRepository).save(user);
    }

    @Test
    void updateUser_shouldThrowException_whenUserDoesNotExist() {
        mockValidUser();

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userServiceImpl.updateUser(
                        1L,
                        "Ivan",
                        "ivan@example.com",
                        25
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_shouldThrowException_whenNewEmailAlreadyExists() {
        mockValidUser();

        User user = new User(
                "Ivan",
                "ivan@example.com",
                25
        );
        user.setId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("other@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> userServiceImpl.updateUser(
                        1L,
                        "Ivan",
                        "other@example.com",
                        25
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_shouldSaveUser_whenDataIsValid() {
        mockValidUser();

        User user = new User("Ivan", "ivan@example.com", 25);

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        User result = userServiceImpl.createUser(user);

        assertEquals("Ivan", result.getName());
        verify(userRepository).save(user);

        verify(userEventProducer).sendUserEvent(
                argThat(event ->
                        event.eventId() != null
                                && event.email().equals("ivan@example.com")
                                && event.operation() == UserEvent.Operation.CREATED
                )
        );
    }

    @Test
    void createUser_shouldThrowException_whenEmailAlreadyExists() {
        mockValidUser();

        User user = new User("Ivan", "ivan@example.com", 25);

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> userServiceImpl.createUser(user)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_shouldNotSaveUser_whenValidationFails() {
        User user = new User("", "ivan@example.com", 25);

        when(validator.validate(any(User.class)))
                .thenReturn(Set.of(
                        mock(jakarta.validation.ConstraintViolation.class)
                ));

        assertThrows(
                IllegalArgumentException.class,
                () -> userServiceImpl.createUser(user)
        );

        verify(userRepository, never()).save(any(User.class));
    }
}