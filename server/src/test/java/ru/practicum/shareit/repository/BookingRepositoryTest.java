package ru.practicum.shareit.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserDbRepository userRepository;

    @Autowired
    private ItemDbRepository itemRepository;

    private User owner;
    private User booker;
    private User otherBooker;
    private Item item;

    private Booking pastApproved;
    private Booking currentWaiting;
    private Booking futureApproved;
    private Booking otherFuture;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(user("Иван", "ivan@mail.ru"));
        booker = userRepository.save(user("Пётр", "petr@mail.ru"));
        otherBooker = userRepository.save(user("Мария", "maria@mail.ru"));

        item = new Item();
        item.setName("Дрель");
        item.setDescription("Мощная дрель");
        item.setAvailable(true);
        item.setOwner(owner);
        item = itemRepository.save(item);

        LocalDateTime now = LocalDateTime.now();

        pastApproved = bookingRepository.save(booking(booker,
                now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED));
        currentWaiting = bookingRepository.save(booking(booker,
                now.minusHours(1), now.plusHours(1), BookingStatus.WAITING));
        futureApproved = bookingRepository.save(booking(booker,
                now.plusDays(1), now.plusDays(2), BookingStatus.APPROVED));
        otherFuture = bookingRepository.save(booking(otherBooker,
                now.plusDays(3), now.plusDays(4), BookingStatus.APPROVED));
    }

    @Test
    @DisplayName("Все брони пользователя возвращаются от новых к старым")
    void findAllByBooker_sortedDesc() {
        List<Booking> result = bookingRepository.findAllByBooker(booker.getId());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(futureApproved.getId(), currentWaiting.getId(), pastApproved.getId());
    }

    @Test
    @DisplayName("Текущие брони: начались, но ещё не закончились")
    void findCurrentByBooker() {
        List<Booking> result = bookingRepository.findCurrentByBooker(
                booker.getId(), LocalDateTime.now());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(currentWaiting.getId());
    }

    @Test
    @DisplayName("Прошлые брони: закончились до момента проверки")
    void findPastByBooker() {
        List<Booking> result = bookingRepository.findPastByBooker(
                booker.getId(), LocalDateTime.now());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(pastApproved.getId());
    }

    @Test
    @DisplayName("Будущие брони: начинаются после момента проверки")
    void findFutureByBooker() {
        List<Booking> result = bookingRepository.findFutureByBooker(
                booker.getId(), LocalDateTime.now());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(futureApproved.getId());
    }

    @Test
    @DisplayName("Брони по статусу и пользователю, от новых к старым")
    void findByBookerIdAndStatusOrderByStartDesc() {
        List<Booking> waiting = bookingRepository
                .findByBookerIdAndStatusOrderByStartDesc(booker.getId(), BookingStatus.WAITING);
        assertThat(waiting).extracting(Booking::getId)
                .containsExactly(currentWaiting.getId());

        List<Booking> approved = bookingRepository
                .findByBookerIdAndStatusOrderByStartDesc(booker.getId(), BookingStatus.APPROVED);
        assertThat(approved).extracting(Booking::getId)
                .containsExactly(futureApproved.getId(), pastApproved.getId());
    }

    @Test
    @DisplayName("Начатые одобренные брони по вещам: по id вещи, внутри вещи от новых к старым")
    void findAllByItemIds_past() {
        Booking startedApproved = bookingRepository.save(booking(otherBooker,
                LocalDateTime.now().minusHours(2), LocalDateTime.now().plusHours(2),
                BookingStatus.APPROVED));

        List<Booking> result = bookingRepository.findAllByItemIds(
                List.of(item.getId()), LocalDateTime.now());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(startedApproved.getId(), pastApproved.getId());
    }

    @Test
    @DisplayName("Будущие одобренные брони по вещам: от ранних к поздним")
    void findAllByItemIdsFuture() {
        List<Booking> result = bookingRepository.findAllByItemIdsFuture(
                List.of(item.getId()), LocalDateTime.now());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(futureApproved.getId(), otherFuture.getId());
    }

    @Test
    @DisplayName("Завершённая одобренная бронь конкретного пользователя на конкретную вещь")
    void findFinishedApprovedByBookerAndItem() {
        List<Booking> result = bookingRepository.findFinishedApprovedByBookerAndItem(
                booker.getId(), item.getId(), LocalDateTime.now());

        assertThat(result).extracting(Booking::getId)
                .containsExactly(pastApproved.getId());
    }

    @Test
    @DisplayName("Текущая незавершённая бронь не считается завершённой")
    void findFinishedApprovedByBookerAndItem_ignoresUnfinished() {
        List<Booking> result = bookingRepository.findFinishedApprovedByBookerAndItem(
                otherBooker.getId(), item.getId(), LocalDateTime.now());

        assertThat(result).isEmpty();
    }

    private User user(String name, String email) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        return u;
    }

    private Booking booking(User booker, LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking b = new Booking();
        b.setBooker(booker);
        b.setItem(item);
        b.setStart(start);
        b.setEnd(end);
        b.setStatus(status);
        return b;
    }
}
