package ru.practicum.shareit.request.dto;

import lombok.Data;
import ru.practicum.shareit.item.dto.ItemShortResponse;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ItemRequestDtoResponse {

    private Long requestId;

    private Long requestorId;

    private String description;

    private LocalDateTime created;

    private List<ItemShortResponse> responses;
}
