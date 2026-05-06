package userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import userservice.mapper.UserModelAssembler;
import userservice.model.UserCreateDTO;
import userservice.model.UserResponseDTO;
import userservice.model.UserUpdateDTO;
import userservice.service.UserService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Пользователи", description = "Методы для управления данными пользователей")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserModelAssembler assembler;

    @PostMapping
    @Operation(summary = "Создать нового пользователя")
    @ResponseStatus(HttpStatus.CREATED)
    public EntityModel<UserResponseDTO> create(@RequestBody @Valid UserCreateDTO dto) {
        return assembler.toModel(userService.createUser(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не существует")
    })
    public EntityModel<UserResponseDTO> getById(@PathVariable long id) {
        return assembler.toModel(userService.findById(id));
    }

    @GetMapping("/search/email")
    @Operation(summary = "Получить пользователя по email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не существует")
    })
    public EntityModel<UserResponseDTO> getByEmail(@RequestParam String email) {
        return assembler.toModel(userService.findByEmail(email));
    }

    @GetMapping("/search/username")
    @Operation(summary = "Получить пользователя по имени")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не существует")
    })
    public EntityModel<UserResponseDTO> getByUsername(@RequestParam String username) {
        return assembler.toModel(userService.findByUsername(username));
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей")
    public CollectionModel<EntityModel<UserResponseDTO>> getAll() {
        List<EntityModel<UserResponseDTO>> users = userService.findAll().stream()
                .map(assembler::toModel)
                .toList();
        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getAll()).withSelfRel());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя")
    @ResponseStatus(HttpStatus.OK)
    public EntityModel<UserResponseDTO> update(@PathVariable long id, @RequestBody @Valid UserUpdateDTO dto) {
        return assembler.toModel(userService.updateUser(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя по id")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        userService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}