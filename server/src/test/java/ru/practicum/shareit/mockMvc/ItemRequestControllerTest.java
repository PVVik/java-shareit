package ru.practicum.shareit.mockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.request.controller.ItemRequestController;
import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;
import ru.practicum.shareit.request.service.ItemRequestService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemRequestController.class)
class ItemRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ItemRequestService itemRequestService;

    private static final String USER_ID = "1";

    @Test
    @DisplayName("create: возвращает 201 и созданный запрос")
    void create_returnsCreated() throws Exception {
        ItemRequestDtoResponse response = response(1L, "Нужна дрель");
        when(itemRequestService.create(any(ItemRequestDtoRequest.class), eq(1L))).thenReturn(response);

        mockMvc.perform(post("/requests")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request("Нужна дрель"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Нужна дрель"));

        verify(itemRequestService).create(any(ItemRequestDtoRequest.class), eq(1L));
    }

    @Test
    @DisplayName("create: пустое описание — 400, сервис не вызывается")
    void create_blankDescription_returns400() throws Exception {
        mockMvc.perform(post("/requests")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request("  "))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemRequestService);
    }

    @Test
    @DisplayName("getAllOwn: возвращает 200 и список своих запросов")
    void getAllOwn_returnsList() throws Exception {
        when(itemRequestService.getAllOwn(1L)).thenReturn(List.of(response(1L, "Нужна дрель")));

        mockMvc.perform(get("/requests")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1));

        verify(itemRequestService).getAllOwn(1L);
    }

    @Test
    @DisplayName("getAll: возвращает 200 и список чужих запросов")
    void getAll_returnsList() throws Exception {
        when(itemRequestService.getAll(1L)).thenReturn(List.of(response(1L, "Нужна дрель")));

        mockMvc.perform(get("/requests/all")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(itemRequestService).getAll(1L);
    }

    @Test
    @DisplayName("getById: возвращает 200 и запрос по id")
    void getById_returnsRequest() throws Exception {
        when(itemRequestService.getById(eq(1L), eq(1L))).thenReturn(response(1L, "Нужна дрель"));

        mockMvc.perform(get("/requests/1")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Нужна дрель"));

        verify(itemRequestService).getById(1L, 1L);
    }

    private ItemRequestDtoRequest request(String description) {
        ItemRequestDtoRequest request = new ItemRequestDtoRequest();
        request.setDescription(description);
        return request;
    }

    private ItemRequestDtoResponse response(long id, String description) {
        ItemRequestDtoResponse response = new ItemRequestDtoResponse();
        response.setId(id);
        response.setDescription(description);
        response.setItems(List.of());
        return response;
    }
}

