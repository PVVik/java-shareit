package ru.practicum.shareit.request.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ItemRequestDtoRequest {

    @NotBlank(message = "Текст запроса обязателен к заполнению")
    private String description;
}
