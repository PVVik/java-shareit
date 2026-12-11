package ru.practicum.shareit.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.booking.service.BookingService;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
public class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private UserDbRepository userRepository;
    @Autowired
    private ItemDbRepository itemRepository;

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
    @DisplayName("create: бронь сохраняется в БД со статусом WAITING")
    void create_savesBooking() {
        BookingResponse response = bookingService.create(bookingRequest(
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)), booker.getId());

        assertThat(response.getId()).isNotNull();
        assertThat(response.getStatus()).isEqualTo(BookingStatus.WAITING);
        assertThat(bookingRepository.count()).isEqualTo(1L);
    }

    @Test
    @DisplayName("approve: статус меняется в БД после подтверждения владельцем")
    void approve_updatesStatusInDb() {
        BookingResponse created = bookingService.create(bookingRequest(
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)), booker.getId());

        bookingService.approve(created.getId(), true, owner.getId());

        Booking stored = bookingRepository.findById(created.getId()).orElseThrow();
        assertThat(stored.getStatus()).isEqualTo(BookingStatus.APPROVED);
        assertThat(stored.getApproved()).isTrue();
    }

    @Test
    @DisplayName("getBookings: фильтры по state читаются из БД корректно")
    void getBookings_filtersByState() {
        LocalDateTime now = LocalDateTime.now();
        savedBooking(now.minusDays(3), now.minusDays(1), BookingStatus.APPROVED);
        savedBooking(now.minusDays(1), now.plusDays(1), BookingStatus.APPROVED);
        savedBooking(now.plusDays(1), now.plusDays(3), BookingStatus.WAITING);

        assertThat(bookingService.getBookings(booker.getId(), BookingState.ALL)).hasSize(3);
        assertThat(bookingService.getBookings(booker.getId(), BookingState.PAST)).hasSize(1);
        assertThat(bookingService.getBookings(booker.getId(), BookingState.CURRENT)).hasSize(1);
        assertThat(bookingService.getBookings(booker.getId(), BookingState.FUTURE)).hasSize(1);
        assertThat(bookingService.getBookings(booker.getId(), BookingState.WAITING)).hasSize(1);
    }

    private User user(String suffix) {
        User user = new User();
        user.setName("User " + suffix);
        user.setEmail(suffix + "@mail.ru");
        return user;
    }

    private BookingRequest bookingRequest(LocalDateTime start, LocalDateTime end) {
        BookingRequest request = new BookingRequest();
        request.setItemId(item.getId());
        request.setStart(start);
        request.setEnd(end);
        return request;
    }

    private void savedBooking(LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(start);
        booking.setEnd(end);
        booking.setStatus(status);
        bookingRepository.save(booking);
    }
}
