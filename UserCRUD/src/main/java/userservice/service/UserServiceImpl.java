package userservice.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import userservice.mapper.UserEventMapper;
import userservice.mapper.UserMapper;
import userservice.model.UserCreateDTO;
import userservice.model.UserEntity;
import userservice.model.UserEvent;
import userservice.model.UserEventType;
import userservice.model.UserResponseDTO;
import userservice.model.UserUpdateDTO;
import userservice.repository.UserEventRepository;
import userservice.repository.UserRepository;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserEventRepository userEventRepository;
    private final UserMapper userMapper;
    private final UserEventMapper userEventMapper;

    @Override
    @Transactional
    public UserResponseDTO createUser(UserCreateDTO dto) {
        log.debug("Данные валидны для email: {}", dto.email());

        UserEntity userEntity = userMapper.toEntity(dto);
        UserEntity savedUser = userRepository.saveAndFlush(userEntity);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(savedUser);

        UserEvent userEvent = userEventMapper.responseDTOtoEvent(UserEventType.REGISTRATION, responseDTO);
        userEventRepository.saveAndFlush(userEvent);

        log.info("Пользователь успешно зарегистрирован: ID={}, Email={}",
                savedUser.getId(), savedUser.getEmail());

        return responseDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO findById(long id) {
        log.debug("Запрос findById для ID: {}", id);
        return userRepository.findById(id)
                .map(userMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + id + " не найден"));
    }

    @Override
    public UserResponseDTO findByEmail(String email) {
        log.debug("Запрос findByEmail: {}", email);
        return userRepository.findByEmail(email).map(userMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с email " + email + " не найден"));
    }

    @Override
    public UserResponseDTO findByUsername(String username) {
        log.debug("Запрос findByUsername: {}", username);
        return userRepository.findByName(username).map(userMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с username " + username + " не найден"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    @Override
    public UserResponseDTO updateUser(UserUpdateDTO dto) {
        long id = dto.id();
        log.debug("Запрос на обновление ID {}: {}", id, dto);
        UserEntity existingUser = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + id + " не найден"));

        UserEntity updated = userMapper.updateEntity(dto, existingUser);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(userRepository.saveAndFlush(updated));

        UserEvent userEvent = userEventMapper.responseDTOtoEvent(UserEventType.UPDATE, responseDTO);
        userEventRepository.saveAndFlush(userEvent);

        log.info("Пользователь с id {} успешно обновлен", id);
        return responseDTO;
    }

    @Override
    public UserResponseDTO deleteById(long id) {
        log.debug("Запрос на удаление ID: {}", id);

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Не найден для удаления ID " + id));

        userRepository.delete(user);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(user);
        UserEvent userEvent = userEventMapper.responseDTOtoEvent(UserEventType.DELETING, responseDTO);
        userEventRepository.saveAndFlush(userEvent);

        log.info("Пользователь ID {} удален", id);
        return responseDTO;
    }
}
