package ru.practicum.shareit.item.comments.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentRequest {

    @NotBlank(message = "Комментарий обязателен к заполнению")
    private String text;
}
