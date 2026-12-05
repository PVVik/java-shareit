package ru.practicum.shareit.mockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.comments.dto.CommentRequest;
import ru.practicum.shareit.item.comments.dto.CommentResponse;
import ru.practicum.shareit.item.controller.ItemController;
import ru.practicum.shareit.item.dto.ItemRequest;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.item.service.ItemService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
@DisplayName("ItemController: MockMvc-тесты эндпоинтов")
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ItemService itemService;

    private static final String USER_ID = "1";

    @Test
    @DisplayName("create: возвращает 200 и созданную вещь")
    void create_returnsItem() throws Exception {
        ItemResponse item = itemResponse(1L);
        when(itemService.create(any(ItemRequest.class), eq(1L))).thenReturn(item);

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Дрель"))
                .andExpect(jsonPath("$.description").value("Аккумуляторная"))
                .andExpect(jsonPath("$.available").value(true));

        verify(itemService).create(any(ItemRequest.class), eq(1L));
    }

    @Test
    @DisplayName("create: без заголовка X-Sharer-User-Id — 400")
    void create_missingUserIdHeader_returns400() throws Exception {
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest())))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("create: невалидное тело (нет названия) — 400, сервис не вызывается")
    void create_invalidBody_returns400() throws Exception {
        ItemRequest invalid = itemRequest();
        invalid.setName(null);

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("update: возвращает 200 и обновлённую вещь")
    void update_returnsItem() throws Exception {
        ItemResponse item = itemResponse(1L);
        item.setName("Дрель ударная");
        when(itemService.update(any(ItemRequest.class), eq(1L), eq(1L))).thenReturn(item);

        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Дрель ударная"));
    }

    @Test
    @DisplayName("getById: возвращает 200 и вещь по id")
    void getById_returnsItem() throws Exception {
        when(itemService.getById(1L, 1L)).thenReturn(itemResponse(1L));

        mockMvc.perform(get("/items/1")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    @DisplayName("getAll: возвращает 200 и список вещей пользователя")
    void getAll_returnsList() throws Exception {
        when(itemService.getAll(1L)).thenReturn(List.of(itemResponse(1L), itemResponse(2L)));

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        verify(itemService).getAll(1L);
    }

    @Test
    @DisplayName("search: параметр text передан в сервис, возвращён результат")
    void search_passesText() throws Exception {
        when(itemService.search("дрель", 1L)).thenReturn(List.of(itemResponse(1L)));

        mockMvc.perform(get("/items/search")
                        .header("X-Sharer-User-Id", USER_ID)
                        .param("text", "дрель"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Дрель"));

        verify(itemService).search("дрель", 1L);
    }

    @Test
    @DisplayName("search: без обязательного параметра text — 400")
    void search_missingTextParam_returns400() throws Exception {
        mockMvc.perform(get("/items/search")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("addComment: возвращает 200 и комментарий")
    void addComment_returnsComment() throws Exception {
        CommentResponse comment = commentResponse();
        when(itemService.addComment(eq(1L), eq(1L), any(CommentRequest.class))).thenReturn(comment);

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commentRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Отличная дрель"))
                .andExpect(jsonPath("$.authorName").value("User booker"));

        verify(itemService).addComment(eq(1L), eq(1L), any(CommentRequest.class));
    }

    @Test
    @DisplayName("addComment: пустой текст — 400, сервис не вызывается")
    void addComment_blankText_returns400() throws Exception {
        CommentRequest invalid = commentRequest();
        invalid.setText("  ");

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemService);
    }

    private ItemRequest itemRequest() {
        ItemRequest request = new ItemRequest();
        request.setName("Дрель");
        request.setDescription("Аккумуляторная");
        request.setAvailable(true);
        return request;
    }

    private ItemResponse itemResponse(long id) {
        ItemResponse item = new ItemResponse();
        item.setId(id);
        item.setName("Дрель");
        item.setDescription("Аккумуляторная");
        item.setAvailable(true);
        return item;
    }

    private CommentRequest commentRequest() {
        CommentRequest request = new CommentRequest();
        request.setText("Отличная дрель");
        return request;
    }

    private CommentResponse commentResponse() {
        return new CommentResponse(1L, "Отличная дрель", "User booker", LocalDateTime.now());
    }
}

