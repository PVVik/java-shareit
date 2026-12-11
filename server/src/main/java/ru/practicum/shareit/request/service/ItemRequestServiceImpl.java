package ru.practicum.shareit.request.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemShortResponse;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemRequestServiceImpl implements ItemRequestService {

    private final ItemRequestRepository itemRequestRepository;
    private final UserService userService;
    private final ItemService itemService;

    @Override
    public ItemRequestDtoResponse create(ItemRequestDtoRequest request, Long userId) {
        User user = userService.getEntityById(userId);

        ItemRequestModel requestModel = ItemRequestMapper.mapToEntity(request, user);
        ItemRequestModel created = itemRequestRepository.save(requestModel);

        log.info("Создали запрос с id {}", created.getId());

        return ItemRequestMapper.mapToDto(created);
    }

    @Override
    public List<ItemRequestDtoResponse> getAllOwn(Long userId) {
        userService.existsById(userId);

        List<ItemRequestModel> requests = itemRequestRepository.findAllByRequestorIdOrderByCreatedDesc(userId);

        log.info("Вернули список всех запросов, созданных пользователем {}", userId);

        if (requests.isEmpty()) {
            return List.of();
        }

        return getListItemsWithRequests(requests);
    }

    @Override
    public List<ItemRequestDtoResponse> getAll(Long userId) {
        userService.existsById(userId);
        List<ItemRequestModel> requests = itemRequestRepository.findAllByRequestorIdNotOrderByCreatedDesc(userId);

        log.info("Вернули список всех запросов, исключая созданных пользователем {}", userId);

        return getListItemsWithRequests(requests);
    }

    @Override
    public ItemRequestDtoResponse getById(Long reqId, Long userId) {
        userService.existsById(userId);

        ItemRequestModel request = itemRequestRepository.findById(reqId).orElseThrow(() -> {
            log.warn("Запроса с id {} не существует", reqId);
            return new NotFoundException(String.format("Запроса с id %d не существует", reqId));
        });

        List<Item> items = itemService.findAllByRequestId(reqId);
        List<ItemShortResponse> responses = items.stream()
                .map(ItemMapper::mapToItemShortResponse)
                .toList();
        ItemRequestDtoResponse response = ItemRequestMapper.mapToDto(request);
        response.setItems(responses);

        log.info("Вернули запрос по id {}", reqId);

        return response;
    }

    private List<ItemRequestDtoResponse> getListItemsWithRequests(List<ItemRequestModel> requests) {
        List<Long> requestsIds = requests.stream()
                .map(ItemRequestModel::getId)
                .toList();
        List<Item> items = itemService.findAllByRequestIdIn(requestsIds);

        Map<Long, List<Item>> itemsByRequestId = items.stream()
                .collect(Collectors.groupingBy(item -> item.getRequest().getId()));

        return requests.stream()
                .map(ItemRequestMapper::mapToDto)
                .peek(dto -> {
                    List<ItemShortResponse> responses = itemsByRequestId
                            .getOrDefault(dto.getId(), List.of())
                            .stream()
                            .map(ItemMapper::mapToItemShortResponse)
                            .toList();
                    dto.setItems(responses);
                })
                .toList();
    }
}
