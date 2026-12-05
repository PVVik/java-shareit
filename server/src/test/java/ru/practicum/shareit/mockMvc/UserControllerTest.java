package ru.practicum.shareit.mockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.user.controller.UserController;
import ru.practicum.shareit.user.dto.UserRequest;
import ru.practicum.shareit.user.dto.UserResponse;
import ru.practicum.shareit.user.service.UserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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

    @Test
    @DisplayName("create: возвращает 201 и созданного пользователя")
    void create_returnsCreated() throws Exception {
        when(userService.create(any(UserRequest.class))).thenReturn(userResponse(1L));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest("Иван", "ivan@mail.ru"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@mail.ru"));

        verify(userService).create(any(UserRequest.class));
    }

    @Test
    @DisplayName("create: некорректный email — 400, сервис не вызывается")
    void create_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest("Иван", "не-почта"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("create: пустое имя — 400, сервис не вызывается")
    void create_blankName_returns400() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest("  ", "ivan@mail.ru"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("update: возвращает 200 и обновлённого пользователя")
    void update_returnsUser() throws Exception {
        UserResponse updated = userResponse(1L);
        updated.setName("Пётр");
        when(userService.update(any(UserRequest.class), eq(1L))).thenReturn(updated);

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest("Пётр", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Пётр"));

        verify(userService).update(any(UserRequest.class), eq(1L));
    }

    @Test
    @DisplayName("getById: возвращает 200 и пользователя по id")
    void getById_returnsUser() throws Exception {
        when(userService.getById(1L)).thenReturn(userResponse(1L));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ivan@mail.ru"));

        verify(userService).getById(1L);
    }

    @Test
    @DisplayName("delete: возвращает 200, сервис вызван")
    void delete_returns200() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk());

        verify(userService).delete(1L);
    }

    private UserRequest userRequest(String name, String email) {
        UserRequest request = new UserRequest();
        request.setName(name);
        request.setEmail(email);
        return request;
    }

    private UserResponse userResponse(long id) {
        UserResponse response = new UserResponse();
        response.setId(id);
        response.setName("Иван");
        response.setEmail("ivan@mail.ru");
        return response;
    }
}
