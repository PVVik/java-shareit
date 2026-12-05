package ru.practicum.shareit.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ErrorHandler errorHandler;

    private static final String NOT_FOUND_PATH = "/not-found-test";
    private static final String ALREADY_EXISTS_PATH = "/already-exists-test";
    private static final String VALIDATION_PATH = "/validation-test";

    @org.springframework.boot.test.context.TestConfiguration
    static class TestControllerConfig {
        @org.springframework.web.bind.annotation.RestController
        static class TestController {
            @org.springframework.web.bind.annotation.GetMapping(NOT_FOUND_PATH)
            public String throwNotFound() {
                throw new NotFoundException("объект не найден");
            }

            @org.springframework.web.bind.annotation.GetMapping(ALREADY_EXISTS_PATH)
            public String throwAlreadyExists() {
                throw new AlreadyExistsException("объект уже существует");
            }

            @org.springframework.web.bind.annotation.GetMapping(VALIDATION_PATH)
            public String throwValidation() {
                throw new ValidationException("некорректные данные");
            }
        }
    }

    @Test
    @DisplayName("NotFoundException мапится в ErrorResponse с сообщением исключения")
    void handleNotFoundException() {
        ErrorResponse response = errorHandler.handleNotFoundException(new NotFoundException("текст"));

        assertThat(response.message()).isEqualTo("текст");
    }

    @Test
    @DisplayName("AlreadyExistsException мапится в ErrorResponse с сообщением исключения")
    void handleAlreadyExistsException() {
        ErrorResponse response = errorHandler
                .handleAlreadyExistsException(new AlreadyExistsException("текст"));

        assertThat(response.message()).isEqualTo("текст");
    }

    @Test
    @DisplayName("ValidationException мапится в ErrorResponse с сообщением исключения")
    void handleValidationException() {
        ErrorResponse response = errorHandler.handleValidationException(new ValidationException("текст"));

        assertThat(response.message()).isEqualTo("текст");
    }

    @Test
    @DisplayName("NotFoundException возвращает 404 с телом ошибки")
    void notFound_returnsHttpStatus404() throws Exception {
        MvcResult result = mockMvc.perform(get(NOT_FOUND_PATH))
                .andExpect(status().isNotFound())
                .andReturn();

        assertThat(bodyOf(result)).contains("объект не найден");
    }

    @Test
    @DisplayName("AlreadyExistsException возвращает 409 с телом ошибки")
    void alreadyExists_returnsHttpStatus409() throws Exception {
        MvcResult result = mockMvc.perform(get(ALREADY_EXISTS_PATH))
                .andExpect(status().isConflict())
                .andReturn();

        assertThat(bodyOf(result)).contains("объект уже существует");
    }

    @Test
    @DisplayName("ValidationException возвращает 400 с телом ошибки")
    void validation_returnsHttpStatus400() throws Exception {
        MvcResult result = mockMvc.perform(get(VALIDATION_PATH))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertThat(bodyOf(result)).contains("некорректные данные");
    }

    private String bodyOf(MvcResult result) {
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }
}
