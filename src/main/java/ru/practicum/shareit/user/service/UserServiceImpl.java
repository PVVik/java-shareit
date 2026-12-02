package ru.practicum.shareit.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserRequest;
import ru.practicum.shareit.user.dto.UserResponse;
import ru.practicum.shareit.user.mapper.UserMapper;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDbRepository userRepository;

    @Override
    public UserResponse create(UserRequest userRequest) {
        return UserMapper.mapToDto(userRepository.save(UserMapper.mapToEntity(userRequest)));
    }

    @Override
    public UserResponse update(UserRequest userRequest, Long userId) {
        User saved = this.getEntityById(userId);
        User updated = UserMapper.mapToUpdateUser(saved, userRequest);

        userRepository.save(updated);

        log.info("Обновили пользователя с id {}", updated.getId());

        return UserMapper.mapToDto(updated);
    }

    @Override
    public UserResponse getById(Long userId) {
        return UserMapper.mapToDto(this.getEntityById(userId));
    }

    @Override
    public void delete(Long userId) {
        userRepository.deleteById(userId);
    }

    @Override
    public void existsById(Long userId) {
        if (!userRepository.existsById(userId)) {
            log.warn("Попытка запросить пользователя по несуществующему id {}", userId);
            throw new NotFoundException(String.format("Пользователя с переданным id %d не существует!", userId));
        }
    }

    @Override
    public User getEntityById(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> {
            log.warn("Пользователь по id {} не был найден", userId);
            return new NotFoundException(String.format("Пользователь с id %d не был найден", userId));
        });

    }
}
