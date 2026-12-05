package ru.practicum.shareit.request;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/requests")
@RequiredArgsConstructor
public class ItemRequestController {

    private final ItemRequestClient itemRequestClient;

    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody ItemRequestDtoRequest request,
                                         @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestClient.create(request, userId);
    }

    @GetMapping
    public ResponseEntity<Object> getAllOwn(@RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestClient.getAllOwn(userId);
    }

    @GetMapping("/all")
    public ResponseEntity<Object> getAll(@RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestClient.getAll(userId);
    }

    @GetMapping("{requestId}")
    public ResponseEntity<Object> getById(@PathVariable Long requestId,
                                          @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemRequestClient.getById(requestId, userId);
    }
}
