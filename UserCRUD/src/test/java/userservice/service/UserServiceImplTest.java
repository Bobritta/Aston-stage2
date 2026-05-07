package userservice.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import userservice.mapper.UserEventMapper;
import userservice.mapper.UserMapper;
import userservice.model.UserCreateDTO;
import userservice.model.UserEntity;
import userservice.model.UserResponseDTO;
import userservice.model.UserUpdateDTO;
import userservice.repository.UserEventRepository;
import userservice.repository.UserRepository;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    UserEventRepository userEventRepository;

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    private final UserEventMapper userEventMapper = Mappers.getMapper(UserEventMapper.class);

    @InjectMocks
    UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, userEventRepository, userMapper, userEventMapper);
    }


    @Test
    void shouldCreateUserWithCorrectEmail() {
        UserCreateDTO userCreateDTO = new UserCreateDTO("testuser", "correct@mail.ru", 18);
        UserEntity entity = UserEntity.builder().name("testuser").build();
        when(userRepository.saveAndFlush(any())).thenReturn(entity);

        UserResponseDTO response = userService.createUser(userCreateDTO);

        assertEquals(response.name(), userCreateDTO.name());
        verify(userRepository).saveAndFlush(any());
    }

    @Test
    void shouldFindByIdWhenUserExists() {
        UserEntity entity = UserEntity.builder().id(1L).name("testuser").createdAt(Instant.now()).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));

        UserResponseDTO response = userService.findById(1L);

        assertEquals(1L, response.userId());
        assertEquals("testuser", response.name());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldFindByNameWhenUserExists() {
        UserEntity entity = UserEntity.builder().id(1L).name("testuser").build();
        when(userRepository.findByName("testuser")).thenReturn(Optional.of(entity));

        UserResponseDTO response = userService.findByUsername("testuser");

        assertEquals(1L, response.userId());
        assertEquals("testuser", response.name());
        verify(userRepository).findByName("testuser");
    }

    @Test
    void shouldFindByEmailWhenUserExists() {
        UserEntity entity = UserEntity.builder().id(1L).name("testuser").email("Email@mail.ru").build();
        when(userRepository.findByEmail("Email@mail.ru")).thenReturn(Optional.of(entity));

        UserResponseDTO response = userService.findByEmail("Email@mail.ru");

        assertEquals(1L, response.userId());
        assertEquals("testuser", response.name());
        verify(userRepository).findByEmail("Email@mail.ru");
    }

    @Test
    void shouldThrowException_WhenFindById_WhenUserNotExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.findById(1L));
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowException_WhenFindByName_WhenUserNotExists() {
        when(userRepository.findByName("Name")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.findByUsername("Name"));
        verify(userRepository).findByName("Name");
    }

    @Test
    void shouldThrowException_WhenFindByEmail_WhenUserNotExists() {
        when(userRepository.findByEmail("Email@mail.ru")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.findByEmail("Email@mail.ru"));
        verify(userRepository).findByEmail("Email@mail.ru");
    }

    @Test
    void shouldFindAllUsers() {
        UserEntity entity1 = UserEntity.builder().id(1L).name("user1").build();
        UserEntity entity2 = UserEntity.builder().id(2L).name("user2").build();
        when(userRepository.findAll()).thenReturn(java.util.List.of(entity1, entity2));

        var response = userService.findAll();

        assertEquals(2, response.size());
        assertEquals("user1", response.get(0).name());
        assertEquals("user2", response.get(1).name());
        verify(userRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoUsers() {
        when(userRepository.findAll()).thenReturn(java.util.List.of());

        var response = userService.findAll();

        assertNotNull(response);
        assertEquals(0, response.size());
        verify(userRepository).findAll();
    }

    @Test
    void shouldUpdateUser_IfExists() {
        long id = 1L;
        Instant originalCreatedAt = Instant.now().minusSeconds(3600);

        UserEntity existingEntity = UserEntity.builder()
                .id(id)
                .name("oldName")
                .email("old@mail.ru")
                .age(25)
                .createdAt(originalCreatedAt)
                .build();

        UserUpdateDTO updateDTO = UserUpdateDTO
                .builder().name("newName").email("new@mail.ru").age(30).build();

        when(userRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(userRepository.saveAndFlush(any(UserEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO response = userService.updateUser(id, updateDTO);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).saveAndFlush(userCaptor.capture());

        UserEntity savedEntity = userCaptor.getValue();
        assertEquals("newName", savedEntity.getName());
        assertEquals("new@mail.ru", savedEntity.getEmail());
        assertEquals(30, savedEntity.getAge());
        assertEquals(id, savedEntity.getId(), "ID не должен измениться");
        assertEquals(originalCreatedAt, savedEntity.getCreatedAt(), "Дата создания должна сохраниться");

        assertNotNull(response);
        assertEquals(id, response.userId());
        assertEquals("newName", response.name());
        assertEquals("new@mail.ru", response.email());
        assertNotNull(response.createdAt());
    }

    @Test
    void shouldThrowException_WhenUpdateUser_IfNotExists() {
        long id = 1L;
        UserUpdateDTO updateDTO = UserUpdateDTO
                .builder().name("newName").email("Bad@mail.ru").age(30).build();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.updateUser(id, updateDTO));
        verify(userRepository).findById(id);
    }

    @Test
    void shouldDeleteByIdWhenUserExists() {
        UserEntity entity = UserEntity.builder().id(1L).name("testuser").createdAt(Instant.now()).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));

        UserResponseDTO response = userService.deleteById(1L);

        assertEquals(1L, response.userId());
        assertEquals("testuser", response.name());
        verify(userRepository).delete(entity);
    }

    @Test
    void shouldThrowException_WhenDeleteUser_IfNotExists() {
        long id = 1L;
        UserUpdateDTO updateDTO = UserUpdateDTO
                .builder().name("newName").email("Bad@mail.ru").age(30).build();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.deleteById(id));
        verify(userRepository).findById(id);
    }
}