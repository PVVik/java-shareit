package ru.practicum.shareit.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.dto.BookingShortResponse;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.user.dto.UserResponse;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingJsonTest {

    @Autowired
    private JacksonTester<BookingRequest> bookingRequestJson;

    @Autowired
    private JacksonTester<BookingResponse> bookingResponseJson;

    @Autowired
    private JacksonTester<BookingShortResponse> bookingShortResponseJson;

    @Test
    @DisplayName("BookingRequest: сериализация, даты в формате ISO yyyy-MM-dd'T'HH:mm:ss")
    void bookingRequest_serialize_datesInIsoFormat() throws Exception {
        BookingRequest request = new BookingRequest();
        request.setItemId(3L);
        request.setStart(LocalDateTime.of(2026, 12, 20, 12, 0, 0));
        request.setEnd(LocalDateTime.of(2026, 12, 22, 12, 0, 0));

        JsonContent<BookingRequest> result = bookingRequestJson.write(request);

        assertThat(result).extractingJsonPathNumberValue("$.itemId").isEqualTo(3);
        assertThat(result).extractingJsonPathStringValue("$.start")
                .isEqualTo("2026-12-20T12:00:00");
        assertThat(result).extractingJsonPathStringValue("$.end")
                .isEqualTo("2026-12-22T12:00:00");
    }

    @Test
    @DisplayName("BookingRequest: десериализация, даты читаются из ISO-формата")
    void bookingRequest_deserialize_parsesIsoDates() throws Exception {
        String content = """
                {
                  "itemId": 3,
                  "start": "2026-12-20T12:00:00",
                  "end": "2026-12-22T12:00:00"
                }
                """;

        BookingRequest parsed = bookingRequestJson.parse(content).getObject();

        assertThat(parsed.getItemId()).isEqualTo(3L);
        assertThat(parsed.getStart()).isEqualTo(LocalDateTime.of(2026, 12, 20, 12, 0, 0));
        assertThat(parsed.getEnd()).isEqualTo(LocalDateTime.of(2026, 12, 22, 12, 0, 0));
    }

    @Test
    @DisplayName("BookingResponse: сериализация, вложенные DTO и enum, null-поля исключены")
    void bookingResponse_serialize_nestedFieldsAndStatus() throws Exception {
        ItemResponse item = new ItemResponse();
        item.setId(3L);
        item.setName("Дрель");
        item.setAvailable(true);

        UserResponse booker = new UserResponse();
        booker.setId(6L);
        booker.setName("User booker");
        booker.setEmail("booker@mail.ru");

        BookingResponse response = new BookingResponse();
        response.setId(1L);
        response.setItem(item);
        response.setBooker(booker);
        response.setStatus(BookingStatus.WAITING);
        response.setStart(LocalDateTime.of(2026, 12, 20, 12, 0, 0));
        response.setEnd(LocalDateTime.of(2026, 12, 22, 12, 0, 0));

        JsonContent<BookingResponse> result = bookingResponseJson.write(response);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathNumberValue("$.item.id").isEqualTo(3);
        assertThat(result).extractingJsonPathStringValue("$.item.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathStringValue("$.booker.name").isEqualTo("User booker");
        assertThat(result).extractingJsonPathStringValue("$.status").isEqualTo("WAITING");
        assertThat(result).extractingJsonPathStringValue("$.start").isEqualTo("2026-12-20T12:00:00");
        assertThat(result).doesNotHaveJsonPathValue("$.approved");
    }

    @Test
    @DisplayName("BookingResponse: десериализация, enum и даты восстанавливаются из JSON")
    void bookingResponse_deserialize_restoresEnumAndDates() throws Exception {
        String content = """
                {
                  "id": 1,
                  "status": "WAITING",
                  "start": "2026-12-20T12:00:00",
                  "end": "2026-12-22T12:00:00"
                }
                """;

        BookingResponse parsed = bookingResponseJson.parse(content).getObject();

        assertThat(parsed.getStatus()).isEqualTo(BookingStatus.WAITING);
        assertThat(parsed.getStart()).isEqualTo(LocalDateTime.of(2026, 12, 20, 12, 0, 0));
        assertThat(parsed.getEnd()).isEqualTo(LocalDateTime.of(2026, 12, 22, 12, 0, 0));
    }

    @Test
    @DisplayName("BookingShortResponse: сериализация всех полей, даты в ISO")
    void bookingShortResponse_serialize_allFields() throws Exception {
        BookingShortResponse response = new BookingShortResponse(
                5L, 6L,
                LocalDateTime.of(2026, 12, 20, 12, 0, 0),
                LocalDateTime.of(2026, 12, 22, 12, 0, 0));

        JsonContent<BookingShortResponse> result = bookingShortResponseJson.write(response);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(5);
        assertThat(result).extractingJsonPathNumberValue("$.bookerId").isEqualTo(6);
        assertThat(result).extractingJsonPathStringValue("$.start").isEqualTo("2026-12-20T12:00:00");
        assertThat(result).extractingJsonPathStringValue("$.end").isEqualTo("2026-12-22T12:00:00");
    }
}
