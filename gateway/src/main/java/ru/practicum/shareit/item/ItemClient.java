package ru.practicum.shareit.item;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;
import ru.practicum.shareit.item.dto.CommentRequest;
import ru.practicum.shareit.item.dto.ItemRequest;

import java.util.Map;

@Component
public class ItemClient extends BaseClient {

    private static final String API_PREFIX = "/items";

    public ItemClient(RestTemplate rest) {
        super(rest);
    }

    public ResponseEntity<Object> create(ItemRequest itemRequest, Long userId) {
        return post(API_PREFIX, userId, itemRequest);
    }

    public ResponseEntity<Object> update(ItemRequest itemRequest, Long itemId, Long userId) {
        return patch(API_PREFIX + "/" + itemId, userId, itemRequest);
    }

    public ResponseEntity<Object> getAll(Long userId) {
        return get(API_PREFIX, userId);
    }

    public ResponseEntity<Object> getById(Long itemId, Long userId) {
        return get(API_PREFIX + "/" + itemId, userId);
    }

    public ResponseEntity<Object> search(String text, Long userId) {
        return get(API_PREFIX + "?text={text}", userId, Map.of("text", text));
    }

    public ResponseEntity<Object> addComment(CommentRequest commentRequest, Long userId, Long itemId) {
        return post(API_PREFIX + "/" + itemId + "/comment", userId, commentRequest);
    }
}
