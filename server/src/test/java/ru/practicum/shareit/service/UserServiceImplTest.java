package ru.practicum.shareit.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserRequest;
import ru.practicum.shareit.user.dto.UserResponse;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDbRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Иван");
        user.setEmail("ivan@mail.ru");
    }

    @Test
    @DisplayName("Создание пользователя: сохраняет и возвращает ответ с полями")
    void create_ok_returnsResponse() {
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse response = userService.create(userRequest("Иван", "ivan@mail.ru"));

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Иван");
        assertThat(response.getEmail()).isEqualTo("ivan@mail.ru");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Получение пользователя по id возвращает данные")
    void getById_ok() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("ivan@mail.ru");
    }

    @Test
    @DisplayName("Получение несуществующего пользователя выбрасывает NotFoundException")
    void getById_notFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("Обновление: меняются только переданные поля")
    void update_partialBody_updatesOnlyProvidedFields() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.update(userRequest(null, "new@mail.ru"), 1L);

        assertThat(response.getEmail()).isEqualTo("new@mail.ru");
        assertThat(response.getName()).isEqualTo("Иван");
    }

    @Test
    @DisplayName("Обновление несуществующего пользователя выбрасывает NotFoundException")
    void update_notFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(userRequest("Иван", null), 99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("Удаление пользователя вызывает репозиторий")
    void delete_ok() {
        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }


    private UserRequest userRequest(String name, String email) {
        UserRequest request = new UserRequest();
        request.setName(name);
        request.setEmail(email);
        return request;
    }
}
