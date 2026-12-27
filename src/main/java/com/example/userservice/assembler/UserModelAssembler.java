package com.example.userservice.assembler;

import com.example.userservice.controller.UserController;
import com.example.userservice.dto.UserResponse;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Преобразует данные пользователя в HATEOAS-модель.
 * Добавляет ссылки для навигации по API.
 */
@Component
public class UserModelAssembler
        implements RepresentationModelAssembler<UserResponse, EntityModel<UserResponse>> {

    @Override
    public EntityModel<UserResponse> toModel(UserResponse user) {
        return EntityModel.of(
                user,
                linkTo(methodOn(UserController.class)
                        .getUserById(user.id()))
                        .withSelfRel(),
                linkTo(methodOn(UserController.class)
                        .getAllUsers())
                        .withRel("collection")
        );
    }
}