package ru.practicum.shareit.request.service;

import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;

import java.util.List;

public interface ItemRequestService {

    ItemRequestDtoResponse create(ItemRequestDtoRequest request, Long userId);

    List<ItemRequestDtoResponse> getAllOwn(Long userId);

    List<ItemRequestDtoResponse> getAll(Long userId);

    ItemRequestDtoResponse getById(Long reqId, Long userId);
}
