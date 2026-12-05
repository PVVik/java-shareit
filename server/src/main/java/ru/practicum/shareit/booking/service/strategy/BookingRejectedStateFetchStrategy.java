package ru.practicum.shareit.booking.service.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BookingRejectedStateFetchStrategy implements BookingStateFetchStrategy {

    private final BookingRepository bookingRepository;

    @Override
    public List<Booking> find(Long userId, LocalDateTime now) {
        return bookingRepository.findByBookerIdAndStatusOrderByStartDesc(userId, BookingStatus.REJECTED);
    }

    @Override
    public BookingState getState() {
        return BookingState.REJECTED;
    }
}
