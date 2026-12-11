package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingShortResponse;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.comments.dto.CommentRequest;
import ru.practicum.shareit.item.comments.dto.CommentResponse;
import ru.practicum.shareit.item.comments.model.Comment;
import ru.practicum.shareit.item.comments.repository.CommentRepository;
import ru.practicum.shareit.item.dto.ItemRequest;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.user.dto.UserResponse;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final UserService userService;
    private final ItemDbRepository itemRepository;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;
    private final ItemRequestRepository itemRequestRepository;

    @Override
    public ItemResponse create(ItemRequest itemRequest, Long userId) {
        User owner = userService.getEntityById(userId);

        Item item = ItemMapper.mapToEntity(itemRequest, owner);
        if (itemRequest.getRequestId() != null) {
            ItemRequestModel request = itemRequestRepository.findById(itemRequest.getRequestId()).orElseThrow(() -> {
                log.warn("Запроса с id {} не существует", itemRequest.getRequestId());
                return new NotFoundException(String.format("Запроса с id %d не существует", itemRequest.getRequestId()));
            });

            item.setRequest(request);
        }

        Item created = itemRepository.save(item);

        log.info("Создали вещь с id {}", created.getId());

        return ItemMapper.mapToDto(created);
    }

    @Override
    public ItemResponse update(ItemRequest itemRequest, Long itemId, Long userId) {
        itemRepository.existsById(itemId);

        UserResponse user = userService.getById(userId);
        Item saved = getEntityById(itemId);

        validOwner(user.getId(), saved.getOwner().getId());

        Item updated = ItemMapper.mapToUpdate(saved, itemRequest);
        itemRepository.save(updated);

        log.info("Обновили вещь с id {}", updated.getId());

        return ItemMapper.mapToDto(updated);
    }

    @Override
    public ItemResponse getById(Long itemId, Long userId) {
        userService.existsById(userId);

        List<CommentResponse> commentResponses = commentRepository.findAllByItemIdOrderByCreatedDesc(itemId).stream()
                .map(ItemServiceImpl::toCommentResponse)
                .toList();
        ItemResponse itemResponse = ItemMapper.mapToDto(getEntityById(itemId));
        itemResponse.setComments(commentResponses);

        log.info("Получили вещь по id {}", itemId);

        return itemResponse;
    }

    @Override
    public List<ItemResponse> getAll(Long userId) {
        userService.existsById(userId);
        LocalDateTime now = LocalDateTime.now();

        List<Item> items = itemRepository.findAllByOwnerId(userId);
        if (items.isEmpty()) {
            return List.of();
        }

        List<Long> itemIds = items.stream().map(Item::getId).toList();

        Map<Long, List<Booking>> past = bookingRepository.findAllByItemIds(itemIds, now).stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));

        Map<Long, List<Booking>> future = bookingRepository.findAllByItemIdsFuture(itemIds, now).stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));

        Map<Long, List<Comment>> comments = commentRepository
                .findAllByItemIdInOrderByCreatedDesc(itemIds).stream()
                .collect(Collectors.groupingBy(c -> c.getItem().getId()));

        log.info("Получили список вещей пользователя {}", userId);

        return items.stream()
                .map(item -> {
                    ItemResponse dto = ItemMapper.mapToDto(item);

                    past.getOrDefault(item.getId(), List.of()).stream()
                            .findFirst()
                            .ifPresent(b -> dto.setLastBooking(toShort(b)));

                    future.getOrDefault(item.getId(), List.of()).stream()
                            .findFirst()
                            .ifPresent(b -> dto.setNextBooking(toShort(b)));

                    dto.setComments(comments.getOrDefault(item.getId(), List.of()).stream()
                            .map(ItemServiceImpl::toCommentResponse)
                            .toList());

                    return dto;
                })
                .toList();
    }

    @Override
    public List<ItemResponse> search(String text, Long userId) {
        userService.existsById(userId);

        if (text == null || text.isBlank()) {
            log.info("Запрос пустой, вернули пустой список");
            return new ArrayList<>();
        }

        List<Item> items = itemRepository.search(text);

        log.info("Вернули список вещей по запросу {}", text);

        return items.stream()
                .map(ItemMapper::mapToDto)
                .toList();
    }

    @Override
    public Item getEntityById(Long itemId) {
        return itemRepository.findById(itemId).orElseThrow(() -> {
            log.warn("Вещь с id {} не была найдена", itemId);
            return new NotFoundException(String.format("Вещь с id %d не была найдена", itemId));
        });
    }

    @Override
    public CommentResponse addComment(Long itemId, Long userId, CommentRequest commentRequest) {
        validAuthor(userId, itemId);
        User author = userService.getEntityById(userId);
        Item item = getEntityById(itemId);

        Comment comment = new Comment(commentRequest.getText(), author, item, LocalDateTime.now());
        Comment created = commentRepository.save(comment);

        return new CommentResponse(created.getId(), created.getText(), created.getAuthor().getName(), created.getCreated());
    }

    @Override
    public List<Item> findAllByRequestIdIn(List<Long> requestId) {
        return itemRepository.findAllByRequestIdIn(requestId);
    }

    @Override
    public List<Item> findAllByRequestId(Long reqId) {
        return itemRepository.findAllByRequestId(reqId);
    }

    private void validOwner(Long userId, Long ownerId) {
        if (!userId.equals(ownerId)) {
            log.warn("Попытка обновить вещь пользователя {} пользователем {}", ownerId, userId);
            throw new ValidationException("Обновить данные о вещи может только её владелец!");
        }
    }

    private void validAuthor(Long userId, Long itemId) {
        List<Booking> bookings = bookingRepository.findFinishedApprovedByBookerAndItem(userId, itemId, LocalDateTime.now());

        if (bookings.isEmpty()) {
            log.warn("Пользователь {} не брал вещь {} в аренду или бронирование не завершилось", userId, itemId);
            throw new ValidationException(String.format("Пользователь %d не брал вещь %d в аренду или бронирование не завершилось",
                    userId, itemId));
        }
    }

    private BookingShortResponse toShort(Booking b) {
        return new BookingShortResponse(b.getId(), b.getBooker().getId(), b.getStart(), b.getEnd());
    }

    private static CommentResponse toCommentResponse(Comment c) {
        return new CommentResponse(c.getId(), c.getText(), c.getAuthor().getName(), c.getCreated());
    }

}
