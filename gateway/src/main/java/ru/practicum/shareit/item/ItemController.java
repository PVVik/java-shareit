package ru.practicum.shareit.item;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.item.dto.CommentRequest;
import ru.practicum.shareit.item.dto.ItemRequest;

@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemClient itemClient;

    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody ItemRequest itemRequest,
                                         @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemClient.create(itemRequest, userId);
    }

    @PatchMapping("/{itemId}")
    public ResponseEntity<Object> update(@RequestBody ItemRequest itemRequest,
                                         @PathVariable Long itemId,
                                         @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemClient.update(itemRequest, itemId, userId);
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<Object> getById(@PathVariable Long itemId,
                                          @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemClient.getById(itemId, userId);
    }

    @GetMapping
    public ResponseEntity<Object> getAll(@RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemClient.getAll(userId);
    }

    @GetMapping("/search")
    public ResponseEntity<Object> search(@RequestParam String text,
                                         @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return itemClient.search(text, userId);
    }

    @PostMapping("/{itemId}/comment")
    public ResponseEntity<Object> addComment(@PathVariable Long itemId,
                                             @RequestHeader(name = "X-Sharer-User-Id") Long userId,
                                             @RequestBody @Valid CommentRequest commentRequest) {
        return itemClient.addComment(commentRequest, userId, itemId);
    }
}
