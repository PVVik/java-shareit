package ru.practicum.shareit.booking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.mapper.BookingMapper;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final ItemService itemService;
    private final BookingStateFetchStrategyContext context;

    @Override
    public BookingResponse create(BookingRequest bookingRequest, Long userId) {
        User client = userService.getEntityById(userId);
        Item item = itemService.getEntityById(bookingRequest.getItemId());
        validItem(item);
        validBookingDate(bookingRequest);

        Booking newBook = BookingMapper.mapToEntity(bookingRequest, item, client);
        Booking saved = bookingRepository.save(newBook);

        log.info("Создали бронирование с id {}", newBook.getId());

        return BookingMapper.mapToDto(saved);
    }

    @Override
    public BookingResponse approve(Long bookingId, Boolean isApproved, Long userId) {
        Booking booking = getEntityById(bookingId);
        if (!userId.equals(booking.getItem().getOwner().getId())) {
            log.warn("Бронирование {} владельца с id {} пытается обновить пользователь с id {}",
                    bookingId, booking.getItem().getOwner().getId(), userId);
            throw new ValidationException("Изменение данных о бронировании доступно только для владельца");
        }

        booking.setApproved(isApproved);
        if (isApproved) {
            booking.setStatus(BookingStatus.APPROVED);
        } else booking.setStatus(BookingStatus.REJECTED);
        Booking approvedBooking = bookingRepository.save(booking);

        log.info("Изменили статус бронирования");

        return BookingMapper.mapToDto(approvedBooking);
    }

    @Override
    public BookingResponse getById(Long bookingId, Long userId) {
        Booking booking = getEntityById(bookingId);
        checkUserForShowBooking(booking, userId);

        return BookingMapper.mapToDto(booking);
    }

    @Override
    public List<BookingResponse> getBookings(Long userId, BookingState state) {
        userService.existsById(userId);
        LocalDateTime now = LocalDateTime.now();
        BookingStateFetchStrategy strategy = context.getStrategy(state);
        List<Booking> bookings = strategy.find(userId, now);

        return bookings.stream()
                .map(BookingMapper::mapToDto)
                .toList();
    }

    private Booking getEntityById(Long bookingId) {
        return bookingRepository.findById(bookingId).orElseThrow(() -> {
            log.warn("Бронирования с id {} не существует", bookingId);
            return new NotFoundException(String.format("Бронирования с id %d не существует", bookingId));
        });
    }

    private void validItem(Item item) {
        if (!item.isAvailable()) {
            log.warn("Вещь недоступна для бронирования");
            throw new ValidationException("Вещь недоступна для бронирования");
        }
    }

    private void validBookingDate(BookingRequest bookingRequest) {
        if (bookingRequest.getStart().isAfter(bookingRequest.getEnd())) {
            log.warn("Дата окончания бронирования должна быть после даты старта");
            throw new ValidationException("Дата окончания бронирования должна быть после даты старта");
        }
    }

    private void checkUserForShowBooking(Booking booking, Long userId) {
        if (!booking.getBooker().getId().equals(userId) && !booking.getItem().getOwner().getId().equals(userId)) {
            log.warn("Пользователь {} не может просматривать данные о бронировании {}", userId, booking.getId());
            throw new ValidationException("Просмотр данных о бронировании доступен только для владельца или клиента");
        }
    }

}
