package ru.practicum.shareit.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.item.comments.dto.CommentRequest;
import ru.practicum.shareit.item.comments.dto.CommentResponse;
import ru.practicum.shareit.item.comments.model.Comment;
import ru.practicum.shareit.item.comments.repository.CommentRepository;
import ru.practicum.shareit.item.dto.ItemRequest;
import ru.practicum.shareit.item.dto.ItemResponse;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemServiceIntegrationTest {

    @Autowired
    private ItemService itemService;
    @Autowired
    private ItemDbRepository itemRepository;
    @Autowired
    private UserDbRepository userRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private CommentRepository commentRepository;

    private User owner;
    private User booker;
    private Item item;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(user("owner"));
        booker = userRepository.save(user("booker"));

        item = new Item();
        item.setName("Дрель");
        item.setDescription("Аккумуляторная");
        item.setAvailable(true);
        item.setOwner(owner);
        item = itemRepository.save(item);
    }

    @Test
    @DisplayName("create: вещь сохраняется в БД с владельцем")
    void create_savesItem() {
        ItemRequest request = new ItemRequest();
        request.setName("Отвёртка");
        request.setDescription("Крестовая");
        request.setAvailable(true);

        ItemResponse response = itemService.create(request, owner.getId());

        assertThat(response.getId()).isNotNull();

        Item stored = itemRepository.findById(response.getId()).orElseThrow();
        assertThat(stored.getName()).isEqualTo("Отвёртка");
        assertThat(stored.getOwner().getId()).isEqualTo(owner.getId());
    }

    @Test
    @DisplayName("update: владелец меняет название — изменение сохраняется в БД")
    void update_persistsChanges() {
        ItemRequest request = new ItemRequest();
        request.setName("Дрель ударная");

        itemService.update(request, item.getId(), owner.getId());

        Item stored = itemRepository.findById(item.getId()).orElseThrow();
        assertThat(stored.getName()).isEqualTo("Дрель ударная");
        assertThat(stored.getDescription()).isEqualTo("Аккумуляторная");
    }

    @Test
    @DisplayName("getById: возвращает вещь с комментариями из БД")
    void getById_returnsComments() {
        LocalDateTime now = LocalDateTime.now();
        savedBooking(now.minusDays(2), now.minusDays(1));

        Comment comment = new Comment("Отличная дрель", booker, item, LocalDateTime.now());
        commentRepository.save(comment);

        ItemResponse response = itemService.getById(item.getId(), owner.getId());

        assertThat(response.getId()).isEqualTo(item.getId());
        assertThat(response.getComments()).hasSize(1);
        assertThat(response.getComments().get(0).getText()).isEqualTo("Отличная дрель");
        assertThat(response.getComments().get(0).getAuthorName()).isEqualTo("User booker");
    }

    @Test
    @DisplayName("getAll: подставляет последнюю и следующую бронь и комментарии к вещи")
    void getAll_fillsLastNextBookingAndComments() {
        LocalDateTime now = LocalDateTime.now();
        Booking past = savedBooking(now.minusDays(3), now.minusDays(1));
        Booking next = savedBooking(now.plusDays(1), now.plusDays(3));

        Comment comment = new Comment("Полезная вещь", booker, item, LocalDateTime.now());
        commentRepository.save(comment);

        List<ItemResponse> items = itemService.getAll(owner.getId());

        assertThat(items).hasSize(1);
        ItemResponse dto = items.get(0);
        assertThat(dto.getLastBooking()).isNotNull();
        assertThat(dto.getLastBooking().getId()).isEqualTo(past.getId());
        assertThat(dto.getNextBooking()).isNotNull();
        assertThat(dto.getNextBooking().getId()).isEqualTo(next.getId());
        assertThat(dto.getComments()).hasSize(1);
    }

    @Test
    @DisplayName("search: находит вещь по подстроке в названии без учёта регистра")
    void search_findsBySubstring() {
        List<ItemResponse> found = itemService.search("дрел", booker.getId());

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getId()).isEqualTo(item.getId());

        assertThat(itemService.search("несуществующая вещь", booker.getId())).isEmpty();
    }

    @Test
    @DisplayName("addComment: пользователь с завершённой бронью оставляет комментарий — он сохраняется в БД")
    void addComment_withFinishedBooking_savesComment() {
        savedBooking(LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1));

        CommentRequest request = new CommentRequest();
        request.setText("Всё работает");

        CommentResponse response = itemService.addComment(item.getId(), booker.getId(), request);

        assertThat(response.getId()).isNotNull();

        List<Comment> stored = commentRepository.findAllByItemIdOrderByCreatedDesc(item.getId());
        assertThat(stored).hasSize(1);
        assertThat(stored.get(0).getText()).isEqualTo("Всё работает");
        assertThat(stored.get(0).getAuthor().getId()).isEqualTo(booker.getId());
    }

    private User user(String suffix) {
        User user = new User();
        user.setName("User " + suffix);
        user.setEmail(suffix + "@mail.ru");
        return user;
    }

    private Booking savedBooking(LocalDateTime start, LocalDateTime end) {
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(start);
        booking.setEnd(end);
        booking.setStatus(BookingStatus.APPROVED);
        booking.setApproved(true);
        return bookingRepository.save(booking);
    }
}
