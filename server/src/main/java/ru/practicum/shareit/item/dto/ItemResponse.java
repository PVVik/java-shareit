package ru.practicum.shareit.item.dto;

import lombok.Data;
import ru.practicum.shareit.booking.dto.BookingShortResponse;
import ru.practicum.shareit.item.comments.dto.CommentResponse;

import java.util.List;

@Data
public class ItemResponse {

    private Long id;

    private String name;

    private String description;

    private Boolean available;

    private BookingShortResponse lastBooking;

    private BookingShortResponse nextBooking;

    private List<CommentResponse> comments;
}
