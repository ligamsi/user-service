package com.example.userservice.service;

import com.example.userservice.entity.User;
import com.example.userservice.exception.DuplicateEmailException;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.exception.UserNotFoundException;
import com.example.userservice.event.UserEvent;
import com.example.userservice.kafka.UserEventProducer;

import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final Validator validator;
    private final UserEventProducer userEventProducer;

    public UserServiceImpl(
            UserRepository userRepository,
            Validator validator,
            UserEventProducer userEventProducer
    ) {
        this.userRepository = userRepository;
        this.validator = validator;
        this.userEventProducer = userEventProducer;
    }

    @Override
    public User createUser(User user) {
        validateUserData(
                user.getName(),
                user.getEmail(),
                user.getAge()
        );
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateEmailException(
                    "Email is already in use: " + user.getEmail(), null
            );
        }

        logger.info("Creating user with email: {}", user.getEmail());

        User savedUser = userRepository.save(user);

        userEventProducer.sendUserEvent(
                new UserEvent(
                        UUID.randomUUID(),
                        savedUser.getEmail(),
                        UserEvent.Operation.CREATED
                )
        );

        logger.info(
                "User created successfully with ID: {}",
                savedUser.getId()
        );

        return savedUser;
    }

    @Override
    public User getUserById(Long id) {
        logger.info("Finding user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "User with ID " + id + " not found"
                ));

        logger.info("User with ID {} found successfully", id);

        return user;
    }

    @Override
    public List<User> getAllUsers() {
        logger.info("Finding all users");

        List<User> users = userRepository.findAll();

        logger.info("Found {} users", users.size());

        return users;
    }

    @Override
    public User updateUser(Long id, String name, String email, Integer age) {
        validateUserData(name, email, age);

        logger.info("Updating user with ID: {}", id);

        User user = getUserById(id);

        if (!user.getEmail().equals(email)
                && userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "Email is already in use: " + email,
                    null
            );
        }

        user.setName(name);
        user.setEmail(email);
        user.setAge(age);

        User updatedUser = userRepository.save(user);

        logger.info("User with ID {} updated successfully", id);

        return updatedUser;
    }

    @Override
    public void deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);

        User user = getUserById(id);

        userRepository.delete(user);

        userEventProducer.sendUserEvent(
                new UserEvent(
                        UUID.randomUUID(),
                        user.getEmail(),
                        UserEvent.Operation.DELETED
                )
        );

        logger.info("User with ID {} deleted successfully", id);
    }

    private void validateUserData(String name, String email, Integer age) {
        User user = new User(name, email, age);

        var violations = validator.validate(user);

        if (!violations.isEmpty()) {
            StringBuilder errors = new StringBuilder();

            for (var violation : violations) {
                errors.append(violation.getMessage()).append("; ");
            }

            throw new IllegalArgumentException(errors.toString());
        }
    }
}