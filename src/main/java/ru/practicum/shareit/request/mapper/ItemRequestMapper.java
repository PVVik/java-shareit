package ru.practicum.shareit.request.mapper;

import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;

public class ItemRequestMapper {

    public static ItemRequestModel mapToEntity(ItemRequestDtoRequest request, User user) {
        ItemRequestModel model = new ItemRequestModel();
        model.setRequestor(user);
        model.setCreated(LocalDateTime.now());
        model.setDescription(request.getDescription());

        return model;
    }

    public static ItemRequestDtoResponse mapToDto(ItemRequestModel model) {
        ItemRequestDtoResponse response = new ItemRequestDtoResponse();
        response.setRequestId(model.getId());
        response.setDescription(model.getDescription());
        response.setCreated(model.getCreated());
        response.setRequestorId(model.getRequestor().getId());

        return response;
    }

}
