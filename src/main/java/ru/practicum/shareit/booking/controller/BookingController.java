package ru.practicum.shareit.booking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.service.BookingService;

import java.util.List;

@RestController
@RequestMapping(path = "/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@RequestBody @Valid BookingRequest bookingRequest,
                                  @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return bookingService.create(bookingRequest, userId);
    }

    @PatchMapping("/{bookingId}")
    public BookingResponse approve(@PathVariable Long bookingId,
                                   @RequestHeader(name = "X-Sharer-User-Id") Long userId,
                                   @RequestParam(name = "approved") Boolean approved) {
        return bookingService.approve(bookingId, approved, userId);
    }

    @GetMapping("/{bookingId}")
    public BookingResponse getById(@PathVariable Long bookingId,
                                   @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return bookingService.getById(bookingId, userId);
    }

    @GetMapping
    public List<BookingResponse> getBookings(@RequestParam(defaultValue = "ALL") BookingState state,
                                             @RequestHeader(name = "X-Sharer-User-Id") Long userId) {
        return bookingService.getBookings(userId, state);
    }
}
