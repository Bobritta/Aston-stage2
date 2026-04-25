package userservice.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import userservice.model.UserCreateDTO;
import userservice.model.UserResponseDTO;
import userservice.model.UserUpdateDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO createUser(@Valid UserCreateDTO dto);

    UserResponseDTO findById(@Positive long id);

    UserResponseDTO findByEmail(
            @NotBlank(message = "Email не может быть пустым")
            @Email(message = "Некорректный формат email")
            String email);
    UserResponseDTO findByUsername(
            @NotBlank(message = "Имя не может быть пустым")
            String username);

    List<UserResponseDTO> findAll();

    UserResponseDTO updateUser(@Positive long id, @Valid UserUpdateDTO dto);

    UserResponseDTO deleteById(@Positive long id);
}
