package ru.practicum.shareit.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.booking.service.BookingServiceImpl;
import ru.practicum.shareit.booking.service.strategy.BookingStateFetchStrategy;
import ru.practicum.shareit.booking.service.strategy.BookingStateFetchStrategyContext;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserService userService;

    @Mock
    private ItemService itemService;

    @Mock
    private BookingStateFetchStrategyContext context;

    @Mock
    private BookingStateFetchStrategy strategy;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User owner;
    private User booker;
    private Item item;
    private Booking booking;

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
        item.setId(3L);
        item.setName("Дрель");
        item.setAvailable(true);
        item.setOwner(owner);

        booking = new Booking();
        booking.setId(1L);
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(LocalDateTime.now().plusDays(1));
        booking.setEnd(LocalDateTime.now().plusDays(2));
        booking.setStatus(BookingStatus.WAITING);
    }

    private BookingRequest bookingRequest() {
        BookingRequest request = new BookingRequest();
        request.setItemId(3L);
        request.setStart(LocalDateTime.now().plusDays(1));
        request.setEnd(LocalDateTime.now().plusDays(2));
        return request;
    }

    @Test
    @DisplayName("Создание бронирования возвращает ответ со статусом WAITING")
    void create_ok() {
        when(userService.getEntityById(2L)).thenReturn(booker);
        when(itemService.getEntityById(3L)).thenReturn(item);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.create(bookingRequest(), 2L);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.WAITING);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    @DisplayName("Создание бронирования: пользователь не найден выбрасывает NotFoundException")
    void create_userNotFound_throws() {
        when(userService.getEntityById(99L)).thenThrow(new NotFoundException("Пользователя не существует"));

        assertThatThrownBy(() -> bookingService.create(bookingRequest(), 99L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    @DisplayName("Создание бронирования несуществующей вещи выбрасывает NotFoundException")
    void create_itemNotFound_throws() {
        when(userService.getEntityById(2L)).thenReturn(booker);
        when(itemService.getEntityById(3L)).thenThrow(new NotFoundException("Вещь не найдена"));

        assertThatThrownBy(() -> bookingService.create(bookingRequest(), 2L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    @DisplayName("Создание бронирования недоступной вещи выбрасывает ValidationException")
    void create_itemNotAvailable_throws() {
        item.setAvailable(false);
        when(userService.getEntityById(2L)).thenReturn(booker);
        when(itemService.getEntityById(3L)).thenReturn(item);

        assertThatThrownBy(() -> bookingService.create(bookingRequest(), 2L))
                .isInstanceOf(ValidationException.class);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    @DisplayName("Создание с датой конца раньше начала выбрасывает ValidationException")
    void create_endBeforeStart_throws() {
        when(userService.getEntityById(2L)).thenReturn(booker);
        when(itemService.getEntityById(3L)).thenReturn(item);

        BookingRequest request = bookingRequest();
        request.setStart(LocalDateTime.now().plusDays(2));
        request.setEnd(LocalDateTime.now().plusDays(1));

        assertThatThrownBy(() -> bookingService.create(request, 2L))
                .isInstanceOf(ValidationException.class);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    @DisplayName("Подтверждение бронирования меняет статус на APPROVED")
    void approve_ok() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.approve(1L, true, 1L);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.APPROVED);
    }

    @Test
    @DisplayName("Отклонение бронирования меняет статус на REJECTED")
    void approve_reject_ok() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.approve(1L, false, 1L);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.REJECTED);
    }

    @Test
    @DisplayName("Смена статуса не владельцем вещи выбрасывает ValidationException")
    void approve_byNotOwner_throws() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.approve(1L, true, 2L))
                .isInstanceOf(ValidationException.class);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("Смена статуса несуществующего бронирования выбрасывает NotFoundException")
    void approve_notFound_throws() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.approve(99L, true, 1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("Просмотр бронирования владельцем возвращает данные")
    void getById_byOwner_ok() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        BookingResponse response = bookingService.getById(1L, 1L);

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Просмотр бронирования автором возвращает данные")
    void getById_byBooker_ok() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        BookingResponse response = bookingService.getById(1L, 2L);

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Просмотр бронирования посторонним выбрасывает ValidationException")
    void getById_byStranger_throws() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.getById(1L, 3L))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("Просмотр несуществующего бронирования выбрасывает NotFoundException")
    void getById_notFound_throws() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.getById(99L, 2L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("Список бронирований по состоянию возвращает список")
    void getBookings_ok() {
        when(context.getStrategy(BookingState.ALL)).thenReturn(strategy);
        when(strategy.find(eq(2L), any(LocalDateTime.class))).thenReturn(List.of(booking));

        List<BookingResponse> result = bookingService.getBookings(2L, BookingState.ALL);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(1L);
    }
}
