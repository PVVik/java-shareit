package ru.practicum.shareit.item.service;

import ru.practicum.shareit.item.comments.dto.CommentRequest;
import ru.practicum.shareit.item.comments.dto.CommentResponse;
import ru.practicum.shareit.item.dto.ItemRequest;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemService {

    ItemResponse create(ItemRequest itemRequest, Long userId);

    ItemResponse update(ItemRequest itemRequest, Long itemId, Long userId);

    ItemResponse getById(Long itemId, Long userId);

    List<ItemResponse> getAll(Long userId);

    List<ItemResponse> search(String text, Long userId);

    Item getEntityById(Long itemId);

    CommentResponse addComment(Long itemId, Long userId, CommentRequest commentRequest);

    List<Item> findAllByRequestIdIn(List<Long> requestId);

    List<Item> findAllByRequestId(Long reqId);
}
