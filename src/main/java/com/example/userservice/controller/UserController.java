package com.example.userservice.controller;

import com.example.userservice.dto.CreateUserRequest;
import com.example.userservice.dto.UpdateUserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.service.UserService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST-контроллер для управления пользовательскими аккаунтами.
 * Предоставляет API для создания, получения, обновления и удаления пользователей.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(
            UserService userServiceImpl,
            UserMapper userMapper
    ) {
        this.userService = userServiceImpl;
        this.userMapper = userMapper;
    }

    /**
     * Возвращает список всех пользователей.
     *
     * @return список пользователей в формате UserResponse
     */
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    /**
     * Возвращает пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return данные найденного пользователя
     */
    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userMapper.toResponse(
                userService.getUserById(id)
        );
    }

    /**
     * Создаёт нового пользователя.
     *
     * @param request данные для создания пользователя
     * @return HTTP-ответ с данными созданного пользователя и ссылкой на ресурс
     */
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        var user = userService.createUser(
                userMapper.toEntity(request)
        );

        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity
                .created(URI.create("/api/users/" + user.getId()))
                .body(response);
    }

    /**
     * Обновляет данные существующего пользователя.
     *
     * @param id идентификатор пользователя
     * @param request новые данные пользователя
     * @return обновлённые данные пользователя
     */
    @PutMapping("/{id}")
    public UserResponse updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        var user = userService.updateUser(
                id,
                request.name(),
                request.email(),
                request.age()
        );

        return userMapper.toResponse(user);
    }

    /**
     * Удаляет пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}