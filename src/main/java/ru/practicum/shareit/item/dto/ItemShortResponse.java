package ru.practicum.shareit.item.dto;

import lombok.Data;

@Data
public class ItemShortResponse {

    private Long itemId;

    private String itemName;

    private Long ownerId;
}
