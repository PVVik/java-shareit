package ru.practicum.shareit.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.user.dto.UserRequest;
import ru.practicum.shareit.user.dto.UserResponse;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;
import ru.practicum.shareit.user.service.UserService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private UserDbRepository userRepository;

    private UserRequest userRequest(String name, String email) {
        UserRequest request = new UserRequest();
        request.setName(name);
        request.setEmail(email);
        return request;
    }

    @Test
    @DisplayName("create: пользователь сохраняется в БД")
    void create_savesUser() {
        UserResponse response = userService.create(userRequest("Иван", "ivan@mail.ru"));

        assertThat(response.getId()).isNotNull();

        User stored = userRepository.findById(response.getId()).orElseThrow();
        assertThat(stored.getName()).isEqualTo("Иван");
        assertThat(stored.getEmail()).isEqualTo("ivan@mail.ru");
    }

    @Test
    @DisplayName("update: меняется только переданное поле, остальное не трогается")
    void update_persistsPartialChanges() {
        UserResponse created = userService.create(userRequest("Иван", "ivan@mail.ru"));

        UserRequest patch = new UserRequest();
        patch.setName("Пётр");

        userService.update(patch, created.getId());

        User stored = userRepository.findById(created.getId()).orElseThrow();
        assertThat(stored.getName()).isEqualTo("Пётр");
        assertThat(stored.getEmail()).isEqualTo("ivan@mail.ru");
    }

    @Test
    @DisplayName("delete: пользователь удаляется из БД")
    void delete_removesUser() {
        UserResponse created = userService.create(userRequest("Иван", "ivan@mail.ru"));

        userService.delete(created.getId());

        assertThat(userRepository.existsById(created.getId())).isFalse();
    }

}
