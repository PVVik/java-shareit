package ru.practicum.shareit.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.user.dto.UserRequest;
import ru.practicum.shareit.user.dto.UserResponse;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class UserJsonTest {

    @Autowired
    private JacksonTester<UserRequest> requestJson;

    @Autowired
    private JacksonTester<UserResponse> responseJson;

    @Test
    @DisplayName("UserRequest: сериализация и десериализация всех полей")
    void request_serializeAndDeserialize() throws Exception {
        UserRequest request = new UserRequest();
        request.setName("Иван");
        request.setEmail("ivan@mail.ru");

        JsonContent<UserRequest> result = requestJson.write(request);

        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Иван");
        assertThat(result).extractingJsonPathStringValue("$.email").isEqualTo("ivan@mail.ru");

        String content = """
                {
                  "name": "Иван",
                  "email": "ivan@mail.ru"
                }
                """;

        UserRequest parsed = requestJson.parse(content).getObject();

        assertThat(parsed.getName()).isEqualTo("Иван");
        assertThat(parsed.getEmail()).isEqualTo("ivan@mail.ru");
    }

    @Test
    @DisplayName("UserRequest: десериализация без name, только email")
    void request_deserialize_partialBody() throws Exception {
        String content = """
                {"email": "ivan@mail.ru"}
                """;

        UserRequest parsed = requestJson.parse(content).getObject();

        assertThat(parsed.getEmail()).isEqualTo("ivan@mail.ru");
        assertThat(parsed.getName()).isNull();
    }

    @Test
    @DisplayName("UserResponse: сериализация всех полей")
    void response_serialize_allFields() throws Exception {
        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setEmail("ivan@mail.ru");
        response.setName("Иван");

        JsonContent<UserResponse> result = responseJson.write(response);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.email").isEqualTo("ivan@mail.ru");
        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Иван");
    }

}
