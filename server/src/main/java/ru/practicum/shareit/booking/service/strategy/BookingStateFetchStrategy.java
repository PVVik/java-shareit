package ru.practicum.shareit.booking.service.strategy;

import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingStateFetchStrategy {

    List<Booking> find(Long userId, LocalDateTime now);

    BookingState getState();
}
