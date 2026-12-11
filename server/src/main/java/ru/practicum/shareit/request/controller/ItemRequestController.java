package ru.practicum.shareit.request.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;
import ru.practicum.shareit.request.service.ItemRequestService;

import java.util.List;

@RestController
@RequestMapping(path = "/requests")
@RequiredArgsConstructor
public class ItemRequestController {

    private final ItemRequestService itemRequestService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemRequestDtoResponse create(@Valid @RequestBody ItemRequestDtoRequest request,
                                         @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestService.create(request, userId);
    }

    @GetMapping
    public List<ItemRequestDtoResponse> getAllOwn(@RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestService.getAllOwn(userId);
    }

    @GetMapping("/all")
    public List<ItemRequestDtoResponse> getAll(@RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestService.getAll(userId);
    }

    @GetMapping("{requestId}")
    public ItemRequestDtoResponse getById(@PathVariable Long requestId,
                                          @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestService.getById(requestId, userId);
    }
}