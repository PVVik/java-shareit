package ru.practicum.shareit.mockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.controller.BookingController;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.service.BookingService;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.user.dto.UserResponse;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    private static final String USER_ID = "1";

    @Test
    @DisplayName("create: возвращает 201 и созданную бронь")
    void create_returnsCreated() throws Exception {
        BookingResponse booking = response(1L);
        when(bookingService.create(any(BookingRequest.class), eq(1L))).thenReturn(booking);

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(content().json(objectMapper.writeValueAsString(booking)));

        verify(bookingService).create(any(BookingRequest.class), eq(1L));
    }

    @Test
    @DisplayName("create: без заголовка X-Sharer-User-Id — 400")
    void create_missingUserIdHeader_returns400() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingService);
    }

    @Test
    @DisplayName("create: невалидное тело (end в прошлом) — 400, сервис не вызывается")
    void create_invalidBody_returns400() throws Exception {
        BookingRequest invalid = validRequest();
        invalid.setEnd(LocalDateTime.now().minusDays(2));

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingService);
    }

    @Test
    @DisplayName("approve: возвращает 200 и обновлённую бронь")
    void approve_returns200() throws Exception {
        BookingResponse booking = response(1L);
        when(bookingService.approve(1L, true, 1L)).thenReturn(booking);

        mockMvc.perform(patch("/bookings/1")
                        .header("X-Sharer-User-Id", USER_ID)
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(booking)));
    }

    @Test
    @DisplayName("approve: без параметра approved — 400")
    void approve_missingApprovedParam_returns400() throws Exception {
        mockMvc.perform(patch("/bookings/1")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingService);
    }

    @Test
    @DisplayName("getById: возвращает 200 и бронь")
    void getById_returns200() throws Exception {
        BookingResponse booking = response(1L);
        when(bookingService.getById(1L, 1L)).thenReturn(booking);

        mockMvc.perform(get("/bookings/1")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    @DisplayName("getBookings: state по умолчанию ALL, параметры переданы в сервис")
    void getBookings_defaultStateAll() throws Exception {
        List<BookingResponse> list = List.of(response(1L), response(2L));
        when(bookingService.getBookings(1L, BookingState.ALL)).thenReturn(list);

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        verify(bookingService).getBookings(1L, BookingState.ALL);
    }

    @Test
    @DisplayName("getBookings: state=WAITING пробрасывается в сервис")
    void getBookings_passesState() throws Exception {
        when(bookingService.getBookings(1L, BookingState.WAITING)).thenReturn(List.of());

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", USER_ID)
                        .param("state", "WAITING"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(bookingService).getBookings(1L, BookingState.WAITING);
    }

    @Test
    @DisplayName("getBookings: неизвестный state — 400, сервис не вызывается")
    void getBookings_unknownState_returns400() throws Exception {
        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", USER_ID)
                        .param("state", "NOT_A_STATE"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingService);
    }

    private BookingResponse response(long id) {
        BookingResponse booking = new BookingResponse();
        booking.setId(id);

        ItemResponse item = new ItemResponse();
        item.setId(3L);
        item.setName("Дрель");
        item.setDescription("Аккумуляторная");
        item.setAvailable(true);

        UserResponse booker = new UserResponse();
        booker.setId(6L);
        booker.setEmail("booker@mail.ru");
        booker.setName("User booker");

        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStatus(BookingStatus.WAITING);
        booking.setStart(LocalDateTime.of(2026, 12, 20, 12, 0));
        booking.setEnd(LocalDateTime.of(2026, 12, 22, 12, 0));

        return booking;
    }

    private BookingRequest validRequest() {
        BookingRequest request = new BookingRequest();
        request.setItemId(3L);
        request.setStart(LocalDateTime.of(2026, 12, 20, 12, 0));
        request.setEnd(LocalDateTime.of(2026, 12, 22, 12, 0));
        return request;
    }
}

