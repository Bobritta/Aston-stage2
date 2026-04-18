package userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
import userservice.model.UserCreateDTO;
import userservice.model.UserResponseDTO;
import userservice.model.UserUpdateDTO;
import userservice.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Пользователи", description = "Методы для управления данными пользователей")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Создать нового пользователя")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO create(@RequestBody @Valid UserCreateDTO dto) {
        return userService.createUser(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID")
    public UserResponseDTO getById(@PathVariable long id) {
        return userService.findById(id);
    }

    @GetMapping("/search/email")
    @Operation(summary = "Получить пользователя по email")
    public UserResponseDTO getByEmail(@RequestParam String email) {
        return userService.findByEmail(email);
    }

    @GetMapping("/search/username")
    @Operation(summary = "Получить пользователя по имени")
    public UserResponseDTO getByUsername(@RequestParam String username) {
        return userService.findByUsername(username);
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей")
    public List<UserResponseDTO> getAll() {
        return userService.findAll();
    }

    @PutMapping
    @Operation(summary = "Обновить пользователя")
    @ResponseStatus(HttpStatus.OK)
    public UserResponseDTO update(@RequestBody @Valid UserUpdateDTO dto) {
        return userService.updateUser(dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя по id")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public UserResponseDTO delete(@PathVariable long id) {
        return userService.deleteById(id);
    }
}