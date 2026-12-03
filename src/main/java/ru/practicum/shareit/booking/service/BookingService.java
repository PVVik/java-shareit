package ru.practicum.shareit.booking.service;

import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.model.BookingState;

import java.util.List;

public interface BookingService {

    BookingResponse create(BookingRequest bookingRequest, Long userId);

    BookingResponse approve(Long bookingId, Boolean isApproved, Long userId);

    BookingResponse getById(Long bookingId, Long userId);

    List<BookingResponse> getBookings(Long userId, BookingState state);

}
