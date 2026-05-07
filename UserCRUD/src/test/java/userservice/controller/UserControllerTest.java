package userservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import userservice.mapper.UserModelAssembler;
import userservice.model.UserCreateDTO;
import userservice.model.UserResponseDTO;
import userservice.model.UserUpdateDTO;
import userservice.service.UserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @SpyBean
    private UserModelAssembler assembler;

    //region Успешный поиск (4 кейса)
    @Test
    @DisplayName("GET /api/v1/users/{id} — успех")
    void shouldReturnUserById() throws Exception {
        // Given
        UserResponseDTO response = UserResponseDTO.builder()
                .userId(1L)
                .name("Ivan")
                .email("ivan@mail.com")
                .age(25).build();
        when(userService.findById(1L)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));
    }

    @Test
    @DisplayName("GET /api/v1/users/search/email — успех")
    void shouldReturnUserByEmail() throws Exception {
        // Given
        UserResponseDTO response = UserResponseDTO.builder()
                .userId(1L)
                .name("Ivan")
                .email("ivan@mail.com")
                .age(25).build();
        when(userService.findByEmail("ivan@mail.com")).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/v1/users/search/email")
                        .param("email", "ivan@mail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));
    }

    @Test
    @DisplayName("GET /api/v1/users/search/username — успех")
    void shouldReturnUserByName() throws Exception {
        // Given
        UserResponseDTO response = UserResponseDTO.builder()
                .userId(1L)
                .name("Ivan")
                .email("ivan@mail.com")
                .age(25).build();
        when(userService.findByUsername("Ivan")).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/v1/users/search/username")
                        .param("username", "Ivan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.name").value("Ivan"))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));
    }

    @Test
    @DisplayName("GET /api/v1/users — получение списка")
    void shouldReturnAllUsers() throws Exception {
        // Given
        List<UserResponseDTO> users = List.of(
                UserResponseDTO.builder()
                        .userId(1L)
                        .name("Ivan")
                        .email("ivan@mail.com")
                        .age(25).build(),
                UserResponseDTO.builder()
                        .userId(2L)
                        .name("Petr")
                        .email("petr@mail.com")
                        .age(35).build());
        when(userService.findAll()).thenReturn(users);

        // When & Then
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.userResponseDTOList.length()").value(2))
                .andExpect(jsonPath("$._embedded.userResponseDTOList[0].name").value("Ivan"))
                .andExpect(jsonPath("$._embedded.userResponseDTOList[1].name").value("Petr"))
                .andExpect(jsonPath("$._links.self.href").exists());
    }
//endregion

    //region CUD- успех
    @Test
    @DisplayName("DELETE /api/v1/users/{id} - успех и возврат DTO")
    void delete_UserExists_ReturnsNoContentWithBody() throws Exception {
        // Given
        long userId = 1L;

        // When & Then
        when(userService.deleteById(userId)).thenReturn(UserResponseDTO.builder().build());

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("POST /api/v1/users - успех (HttpStatus.CREATED)")
    void create_ReturnsCreatedStatus() throws Exception {
        // Given
        UserCreateDTO dto = new UserCreateDTO("Ivan", "ivan@mail.com", 66);
        UserResponseDTO response = UserResponseDTO.builder()
                .userId(1L)
                .name("Ivan")
                .email("ivan@mail.com")
                .age(25).build();
        when(userService.createUser(any(UserCreateDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value("ivan@mail.com"));
    }

    @Test
    @DisplayName("PUT /api/v1/users - успех (HttpStatus.OK)")
    void update_UserExists_ReturnsUpdatedUser() throws Exception {
        // Given
        UserUpdateDTO updateDto = UserUpdateDTO
                .builder().name("Alla").email("Alla@mail.tv").age(50).build();
        UserResponseDTO response = UserResponseDTO.builder()
                .userId(1L)
                .name("Alla")
                .email("Alla@mail.tv")
                .age(50).build();
        when(userService.updateUser(eq(1L), any(UserUpdateDTO.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.name").value("Alla"))
                .andExpect(jsonPath("$.email").value("Alla@mail.tv"));
    }
    //endregion

    //region RUD - Entity Not Found
    @Test
    @DisplayName("GET /id — возврат 404, если сервис выбросил EntityNotFoundException")
    void shouldReturn404WhenNotFound() throws Exception {
        // Given
        when(userService.findById(999L))
                .thenThrow(new EntityNotFoundException("Пользователь не найден"));

        // When & Then
        mockMvc.perform(get("/api/v1/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("Запрашиваемый ресурс не найден"));
    }

    @Test
    @DisplayName("DELETE /api/v1/users/{id} - ошибка: не найден")
    void delete_UserNotFound_Returns404() throws Exception {
        // Given
        long userId = 999L;
        when(userService.deleteById(userId))
                .thenThrow(new EntityNotFoundException("User not found"));

        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/v1/users - ошибка: пользователь не найден (404)")
    void update_UserNotFound_Returns404() throws Exception {
        // Given
        UserUpdateDTO updateDto = UserUpdateDTO
                .builder().name("Alla").email("Alla@mail.tv").age(50).build();
        when(userService.updateUser(eq(1L), any(UserUpdateDTO.class)))
                .thenThrow(new EntityNotFoundException("User with id 1 not found"));

        // When & Then
        mockMvc.perform(put("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound());
    }
    //endregion

    //region Ошибки валидации ДТО (3 кейса)
    @Test
    @DisplayName("POST /api/v1/users — ошибка валидации (некорректный email)")
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        // Given
        UserCreateDTO invalidDto = new UserCreateDTO("Ivan", "not-an-email", 20);

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("POST — проверка ошибок валидации (пустое имя)")
    void shouldReturnValidationErrors_WhenCreating() throws Exception {
        UserCreateDTO invalidDto = new UserCreateDTO("", "good@mail.by", 10);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации входных данных"))
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @DisplayName("PUT — проверка ошибок валидации при обновлении")
    void shouldReturnValidationErrors_WhenUpdating() throws Exception {
        UserUpdateDTO invalidDto = UserUpdateDTO
                .builder().name("").email("bad-email").age(10).build();

        mockMvc.perform(put("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации входных данных"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }
    //endregion
}
