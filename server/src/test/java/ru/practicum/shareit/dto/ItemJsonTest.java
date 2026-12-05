package ru.practicum.shareit.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.booking.dto.BookingShortResponse;
import ru.practicum.shareit.item.comments.dto.CommentResponse;
import ru.practicum.shareit.item.dto.ItemRequest;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.item.dto.ItemShortResponse;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;

@JsonTest
class ItemJsonTest {

    @Autowired
    private JacksonTester<ItemRequest> itemRequestJson;

    @Autowired
    private JacksonTester<ItemResponse> itemResponseJson;

    @Autowired
    private JacksonTester<ItemShortResponse> itemShortResponseJson;

    @Test
    @DisplayName("ItemRequest: сериализация, requestId присутствует")
    void itemRequest_serialize_allFields() throws Exception {
        ItemRequest request = itemRequest();

        JsonContent<ItemRequest> result = itemRequestJson.write(request);

        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathStringValue("$.description").isEqualTo("Аккумуляторная");
        assertThat(result).extractingJsonPathBooleanValue("$.available").isEqualTo(true);
        assertThat(result).extractingJsonPathNumberValue("$.requestId").isEqualTo(2);
    }

    @Test
    @DisplayName("ItemRequest: null-поле requestId не попадает в JSON")
    void itemRequest_serialize_nullRequestIdExcluded() throws Exception {
        ItemRequest request = itemRequest();
        request.setRequestId(null);

        JsonContent<ItemRequest> result = itemRequestJson.write(request);

        assertThat(result).doesNotHaveJsonPathValue("$.requestId");
    }

    @Test
    @DisplayName("ItemRequest: десериализация, все поля восстанавливаются")
    void itemRequest_deserialize_allFields() throws Exception {
        String content = """
                {
                  "name": "Дрель",
                  "description": "Аккумуляторная",
                  "available": true,
                  "requestId": 2
                }
                """;

        ItemRequest parsed = itemRequestJson.parse(content).getObject();

        assertThat(parsed.getName()).isEqualTo("Дрель");
        assertThat(parsed.getDescription()).isEqualTo("Аккумуляторная");
        assertThat(parsed.getAvailable()).isEqualTo(true);
        assertThat(parsed.getRequestId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("ItemResponse: сериализация, вложенные lastBooking, nextBooking и список comments")
    void itemResponse_serialize_nestedFieldsAndComments() throws Exception {
        BookingShortResponse last = new BookingShortResponse(
                5L, 6L,
                LocalDateTime.of(2026, 12, 1, 12, 0, 0),
                LocalDateTime.of(2026, 12, 5, 12, 0, 0));
        BookingShortResponse next = new BookingShortResponse(
                7L, 8L,
                LocalDateTime.of(2026, 12, 20, 12, 0, 0),
                LocalDateTime.of(2026, 12, 22, 12, 0, 0));

        ItemResponse response = new ItemResponse();
        response.setId(1L);
        response.setName("Дрель");
        response.setDescription("Аккумуляторная");
        response.setAvailable(true);
        response.setLastBooking(last);
        response.setNextBooking(next);
        response.setComments(List.of(commentResponse()));

        JsonContent<ItemResponse> result = itemResponseJson.write(response);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathNumberValue("$.lastBooking.id").isEqualTo(5);
        assertThat(result).extractingJsonPathNumberValue("$.lastBooking.bookerId").isEqualTo(6);
        assertThat(result).extractingJsonPathStringValue("$.lastBooking.start")
                .isEqualTo("2026-12-01T12:00:00");
        assertThat(result).extractingJsonPathNumberValue("$.nextBooking.id").isEqualTo(7);
        assertThat(result).extractingJsonPathStringValue("$.nextBooking.end")
                .isEqualTo("2026-12-22T12:00:00");
        assertThat(result).extractingJsonPathArrayValue("$.comments", hasSize(1));
        assertThat(result).extractingJsonPathStringValue("$.comments[0].text")
                .isEqualTo("Отличная дрель");
        assertThat(result).extractingJsonPathStringValue("$.comments[0].authorName")
                .isEqualTo("User booker");
    }

    @Test
    @DisplayName("ItemResponse: null-поля bookings и comments не попадают в JSON")
    void itemResponse_serialize_nullFieldsExcluded() throws Exception {
        ItemResponse response = new ItemResponse();
        response.setId(1L);
        response.setName("Дрель");
        response.setDescription("Аккумуляторная");
        response.setAvailable(true);

        JsonContent<ItemResponse> result = itemResponseJson.write(response);

        assertThat(result).doesNotHaveJsonPathValue("$.lastBooking");
        assertThat(result).doesNotHaveJsonPathValue("$.nextBooking");
        assertThat(result).doesNotHaveJsonPathValue("$.comments");
    }

    @Test
    @DisplayName("ItemShortResponse: сериализация и десериализация всех полей")
    void itemShortResponse_serializeAndDeserialize() throws Exception {
        ItemShortResponse response = new ItemShortResponse();
        response.setItemId(1L);
        response.setName("Дрель");
        response.setOwnerId(4L);

        JsonContent<ItemShortResponse> result = itemShortResponseJson.write(response);

        assertThat(result).extractingJsonPathNumberValue("$.itemId").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathNumberValue("$.ownerId").isEqualTo(4);

        String content = """
                {
                  "itemId": 1,
                  "name": "Дрель",
                  "ownerId": 4
                }
                """;

        ItemShortResponse parsed = itemShortResponseJson.parse(content).getObject();

        assertThat(parsed.getItemId()).isEqualTo(1L);
        assertThat(parsed.getName()).isEqualTo("Дрель");
        assertThat(parsed.getOwnerId()).isEqualTo(4L);
    }

    private ItemRequest itemRequest() {
        ItemRequest request = new ItemRequest();
        request.setName("Дрель");
        request.setDescription("Аккумуляторная");
        request.setAvailable(true);
        request.setRequestId(2L);
        return request;
    }

    private CommentResponse commentResponse() {
        return new CommentResponse(9L, "Отличная дрель", "User booker", LocalDateTime.now());
    }
}
