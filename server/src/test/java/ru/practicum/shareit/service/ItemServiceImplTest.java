package ru.practicum.shareit.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.item.service.ItemServiceImpl;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.user.dto.UserResponse;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private ItemDbRepository itemRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private ItemRequestRepository itemRequestRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private User owner;
    private User booker;
    private Item item;
    private Comment comment;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setName("Иван");
        owner.setEmail("ivan@mail.ru");

        booker = new User();
        booker.setId(2L);
        booker.setName("Пётр");
        booker.setEmail("petr@mail.ru");

        item = new Item();
        item.setId(5L);
        item.setName("Дрель");
        item.setDescription("Аккумуляторная");
        item.setAvailable(true);
        item.setOwner(owner);

        comment = new Comment("Отличная дрель", booker, item, LocalDateTime.now());
    }

    private ItemRequest itemRequest() {
        ItemRequest request = new ItemRequest();
        request.setName("Дрель");
        request.setDescription("Аккумуляторная");
        request.setAvailable(true);
        return request;
    }

    private Booking booking() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(LocalDateTime.now().minusDays(2));
        booking.setEnd(LocalDateTime.now().minusDays(1));
        return booking;
    }

    @Test
    @DisplayName("Создание вещи сохраняет и возвращает ответ")
    void create_ok() {
        when(userService.getEntityById(1L)).thenReturn(owner);
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemResponse response = itemService.create(itemRequest(), 1L);

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getName()).isEqualTo("Дрель");
        verify(itemRepository).save(any(Item.class));
    }

    @Test
    @DisplayName("Создание вещи с привязкой к существующему запросу")
    void create_withRequestId_ok() {
        ItemRequestModel requestModel = new ItemRequestModel();
        requestModel.setId(2L);
        when(userService.getEntityById(1L)).thenReturn(owner);
        when(itemRequestRepository.findById(2L)).thenReturn(Optional.of(requestModel));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemRequest request = itemRequest();
        request.setRequestId(2L);

        ItemResponse response = itemService.create(request, 1L);

        assertThat(response.getId()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Создание вещи с несуществующим requestId выбрасывает NotFoundException")
    void create_requestIdNotFound_throws() {
        when(userService.getEntityById(1L)).thenReturn(owner);
        when(itemRequestRepository.findById(99L)).thenReturn(Optional.empty());

        ItemRequest request = itemRequest();
        request.setRequestId(99L);

        assertThatThrownBy(() -> itemService.create(request, 1L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(itemRepository);
    }

    @Test
    @DisplayName("Обновление вещи владельцем проходит успешно")
    void update_byOwner_ok() {
        UserResponse ownerResponse = new UserResponse();
        ownerResponse.setId(1L);
        ownerResponse.setName("Иван");
        ownerResponse.setEmail("ivan@mail.ru");
        when(userService.getById(1L)).thenReturn(ownerResponse);
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemRequest patch = itemRequest();
        patch.setName("Перфоратор");

        ItemResponse response = itemService.update(patch, 5L, 1L);

        assertThat(response.getName()).isEqualTo("Перфоратор");
    }

    @Test
    @DisplayName("Обновление вещи не владельцем выбрасывает ValidationException")
    void update_byNotOwner_throws() {
        UserResponse stranger = new UserResponse();
        stranger.setId(2L);
        stranger.setName("Пётр");
        stranger.setEmail("petr@mail.ru");
        when(userService.getById(2L)).thenReturn(stranger);
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> itemService.update(itemRequest(), 5L, 2L))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("Обновление несуществующей вещи выбрасывает NotFoundException")
    void update_itemNotFound_throws() {
        UserResponse ownerResponse = new UserResponse();
        ownerResponse.setId(1L);
        when(userService.getById(1L)).thenReturn(ownerResponse);
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.update(itemRequest(), 99L, 1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("Получение вещи по id возвращает данные с комментариями")
    void getById_ok() {
        when(commentRepository.findAllByItemIdOrderByCreatedDesc(5L)).thenReturn(List.of(comment));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));

        ItemResponse response = itemService.getById(5L, 1L);

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getComments()).hasSize(1);
    }

    @Test
    @DisplayName("Получение несуществующей вещи выбрасывает NotFoundException")
    void getById_itemNotFound_throws() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.getById(99L, 1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("Список вещей пользователя возвращает вещи с бронированиями и комментариями")
    void getAll_ok() {
        Booking past = booking();
        when(itemRepository.findAllByOwnerId(1L)).thenReturn(List.of(item));
        when(bookingRepository.findAllByItemIds(anyList(), any(LocalDateTime.class))).thenReturn(List.of(past));
        when(bookingRepository.findAllByItemIdsFuture(anyList(), any(LocalDateTime.class))).thenReturn(List.of());
        when(commentRepository.findAllByItemIdInOrderByCreatedDesc(List.of(5L))).thenReturn(List.of(comment));

        List<ItemResponse> result = itemService.getAll(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLastBooking()).isNotNull();
        assertThat(result.get(0).getComments()).hasSize(1);
    }

    @Test
    @DisplayName("Список вещей пустого пользователя возвращает пустой список")
    void getAll_empty_returnsEmptyList() {
        when(itemRepository.findAllByOwnerId(1L)).thenReturn(List.of());

        assertThat(itemService.getAll(1L)).isEmpty();
        verifyNoInteractions(bookingRepository);
    }

    @Test
    @DisplayName("Поиск по тексту возвращает найденные вещи")
    void search_withText_returnsMatches() {
        when(itemRepository.search("дрел")).thenReturn(List.of(item));

        List<ItemResponse> result = itemService.search("дрел", 1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Дрель");
    }

    @Test
    @DisplayName("Поиск с пустым текстом возвращает пустой список")
    void search_blankText_returnsEmptyList() {
        assertThat(itemService.search("   ", 1L)).isEmpty();
        assertThat(itemService.search(null, 1L)).isEmpty();
        verify(itemRepository, never()).search(anyString());
    }

    @Test
    @DisplayName("Добавление комментария автором, бравшим вещь, проходит успешно")
    void addComment_ok() {
        when(bookingRepository.findFinishedApprovedByBookerAndItem(eq(2L), eq(5L), any(LocalDateTime.class)))
                .thenReturn(List.of(booking()));
        when(userService.getEntityById(2L)).thenReturn(booker);
        when(itemRepository.findById(5L)).thenReturn(Optional.of(item));
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        CommentRequest request = new CommentRequest();
        request.setText("Отличная дрель");

        CommentResponse response = itemService.addComment(5L, 2L, request);

        assertThat(response.getAuthorName()).isEqualTo("Пётр");
        assertThat(response.getText()).isEqualTo("Отличная дрель");
    }

    @Test
    @DisplayName("Комментарий от пользователя, не бравшего вещь, выбрасывает ValidationException")
    void addComment_neverBooked_throws() {
        when(bookingRepository.findFinishedApprovedByBookerAndItem(eq(2L), eq(5L), any(LocalDateTime.class)))
                .thenReturn(List.of());

        CommentRequest request = new CommentRequest();
        request.setText("Отличная дрель");

        assertThatThrownBy(() -> itemService.addComment(5L, 2L, request))
                .isInstanceOf(ValidationException.class);
        verifyNoInteractions(commentRepository);
    }

    @Test
    @DisplayName("Получение несуществующей вещи через getEntityById выбрасывает NotFoundException")
    void getEntityById_notFound_throws() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.getEntityById(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
