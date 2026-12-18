package com.example.userservice.controller;

import com.example.userservice.assembler.UserModelAssembler;
import com.example.userservice.dto.CreateUserRequest;
import com.example.userservice.dto.UpdateUserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * REST-контроллер для управления пользовательскими аккаунтами.
 * Предоставляет API для создания, получения, обновления и удаления пользователей.
 */
@RestController
@RequestMapping("/api/users")
@Tag(
        name = "Users",
        description = "API для управления пользователями"
)
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final UserModelAssembler userModelAssembler;

    public UserController(
            UserService userService,
            UserMapper userMapper,
            UserModelAssembler userModelAssembler
    ) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.userModelAssembler = userModelAssembler;
    }

    /**
     * Возвращает список всех пользователей.
     *
     * @return коллекция пользователей с HATEOAS-ссылками
     */
    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список пользователей со ссылками для навигации."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список пользователей успешно получен"
    )
    @GetMapping
    public CollectionModel<EntityModel<UserResponse>> getAllUsers() {
        List<EntityModel<UserResponse>> users = userService.getAllUsers()
                .stream()
                .map(userMapper::toResponse)
                .map(userModelAssembler::toModel)
                .toList();

        return CollectionModel.of(
                users,
                org.springframework.hateoas.server.mvc.WebMvcLinkBuilder
                        .linkTo(
                                org.springframework.hateoas.server.mvc.WebMvcLinkBuilder
                                        .methodOn(UserController.class)
                                        .getAllUsers()
                        )
                        .withSelfRel()
        );
    }

    /**
     * Возвращает пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return данные пользователя со ссылками
     */
    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает пользователя с указанным идентификатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @GetMapping("/{id}")
    public EntityModel<UserResponse> getUserById(
            @Parameter(description = "Идентификатор пользователя", example = "1")
            @PathVariable Long id
    ) {
        UserResponse user = userMapper.toResponse(
                userService.getUserById(id)
        );

        return userModelAssembler.toModel(user);
    }

    /**
     * Создаёт нового пользователя.
     *
     * @param request данные для создания пользователя
     * @return HTTP-ответ с созданным пользователем и HATEOAS-ссылками
     */
    @Operation(
            summary = "Создать пользователя",
            description = "Создаёт пользователя и возвращает его данные со ссылками."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные пользователя"),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже существует")
    })
    @PostMapping
    public ResponseEntity<EntityModel<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        var user = userService.createUser(
                userMapper.toEntity(request)
        );

        UserResponse response = userMapper.toResponse(user);
        EntityModel<UserResponse> model = userModelAssembler.toModel(response);

        return ResponseEntity
                .created(URI.create("/api/users/" + user.getId()))
                .body(model);
    }

    /**
     * Обновляет данные существующего пользователя.
     *
     * @param id идентификатор пользователя
     * @param request новые данные пользователя
     * @return обновлённый пользователь со ссылками
     */
    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные пользователя с указанным идентификатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлён"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные пользователя"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже существует")
    })
    @PutMapping("/{id}")
    public EntityModel<UserResponse> updateUser(
            @Parameter(description = "Идентификатор пользователя", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        var user = userService.updateUser(
                id,
                request.name(),
                request.email(),
                request.age()
        );

        return userModelAssembler.toModel(
                userMapper.toResponse(user)
        );
    }

    /**
     * Удаляет пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     */
    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя с указанным идентификатором."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @Parameter(description = "Идентификатор пользователя", example = "1")
            @PathVariable Long id
    ) {
        userService.deleteUser(id);
    }
}