package ru.practicum.shareit.request;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;

@Component
public class ItemRequestClient extends BaseClient {

    private static final String API_PREFIX = "/requests";

    public ItemRequestClient(RestTemplate rest) {
        super(rest);
    }

    public ResponseEntity<Object> create(ItemRequestDtoRequest request, Long userId) {
        return post(API_PREFIX, userId, request);
    }

    public ResponseEntity<Object> getAllOwn(Long userId) {
        return get(API_PREFIX, userId);
    }

    public ResponseEntity<Object> getAll(Long userId) {
        return get(API_PREFIX + "/all", userId);
    }

    public ResponseEntity<Object> getById(Long reqId, Long userId) {
        return get(API_PREFIX + "/" + reqId, userId);
    }
}
