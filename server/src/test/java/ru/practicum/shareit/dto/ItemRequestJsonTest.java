package ru.practicum.shareit.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.item.dto.ItemShortResponse;
import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;

@JsonTest
class ItemRequestJsonTest {

    @Autowired
    private JacksonTester<ItemRequestDtoRequest> requestJson;

    @Autowired
    private JacksonTester<ItemRequestDtoResponse> responseJson;

    @Test
    @DisplayName("ItemRequestDtoRequest: сериализация и десериализация description")
    void request_serializeAndDeserialize() throws Exception {
        ItemRequestDtoRequest request = new ItemRequestDtoRequest();
        request.setDescription("Нужна дрель");

        JsonContent<ItemRequestDtoRequest> result = requestJson.write(request);

        assertThat(result).extractingJsonPathStringValue("$.description").isEqualTo("Нужна дрель");

        String content = """
                {"description": "Нужна дрель"}
                """;

        ItemRequestDtoRequest parsed = requestJson.parse(content).getObject();

        assertThat(parsed.getDescription()).isEqualTo("Нужна дрель");
    }

    @Test
    @DisplayName("ItemRequestDtoResponse: сериализация, created в ISO, items вложены")
    void response_serialize_withItems() throws Exception {
        ItemShortResponse item = new ItemShortResponse();
        item.setItemId(1L);
        item.setName("Дрель");
        item.setOwnerId(4L);

        ItemRequestDtoResponse response = new ItemRequestDtoResponse();
        response.setId(2L);
        response.setRequestorId(6L);
        response.setDescription("Нужна дрель");
        response.setCreated(LocalDateTime.of(2026, 12, 5, 12, 0, 0));
        response.setItems(List.of(item));

        JsonContent<ItemRequestDtoResponse> result = responseJson.write(response);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(2);
        assertThat(result).extractingJsonPathNumberValue("$.requestorId").isEqualTo(6);
        assertThat(result).extractingJsonPathStringValue("$.description").isEqualTo("Нужна дрель");
        assertThat(result).extractingJsonPathStringValue("$.created")
                .isEqualTo("2026-12-05T12:00:00");
        assertThat(result).extractingJsonPathNumberValue("$.items[0].itemId").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.items[0].name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathNumberValue("$.items[0].ownerId").isEqualTo(4);
    }

    @Test
    @DisplayName("ItemRequestDtoResponse: пустой items сериализуется пустым массивом")
    void response_serialize_emptyItems() throws Exception {
        ItemRequestDtoResponse response = new ItemRequestDtoResponse();
        response.setId(2L);
        response.setDescription("Нужна дрель");
        response.setItems(List.of());

        JsonContent<ItemRequestDtoResponse> result = responseJson.write(response);

        assertThat(result).extractingJsonPathArrayValue("$.items", hasSize(0));
    }

    @Test
    @DisplayName("ItemRequestDtoResponse: десериализация, created читается из ISO-формата")
    void response_deserialize() throws Exception {
        String content = """
                {
                  "id": 2,
                  "requestorId": 6,
                  "description": "Нужна дрель",
                  "created": "2026-12-05T12:00:00"
                }
                """;

        ItemRequestDtoResponse parsed = responseJson.parse(content).getObject();

        assertThat(parsed.getId()).isEqualTo(2L);
        assertThat(parsed.getRequestorId()).isEqualTo(6L);
        assertThat(parsed.getDescription()).isEqualTo("Нужна дрель");
        assertThat(parsed.getCreated()).isEqualTo(LocalDateTime.of(2026, 12, 5, 12, 0, 0));
    }
}
