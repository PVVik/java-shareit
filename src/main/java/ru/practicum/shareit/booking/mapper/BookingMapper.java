package ru.practicum.shareit.booking.mapper;

import ru.practicum.shareit.booking.dto.BookingRequest;
import ru.practicum.shareit.booking.dto.BookingResponse;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.mapper.UserMapper;
import ru.practicum.shareit.user.model.User;

public class BookingMapper {

    public static Booking mapToEntity(BookingRequest bookingRequest, Item item, User booker) {
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStart(bookingRequest.getStart());
        booking.setEnd(bookingRequest.getEnd());
        booking.setStatus(BookingStatus.WAITING);
        booking.setApproved(null);

        return booking;
    }

    public static BookingResponse mapToDto(Booking booking) {
        BookingResponse bookingResponse = new BookingResponse();
        bookingResponse.setId(booking.getId());
        bookingResponse.setBooker(UserMapper.mapToDto(booking.getBooker()));
        bookingResponse.setItem(ItemMapper.mapToDto(booking.getItem()));
        bookingResponse.setStart(booking.getStart());
        bookingResponse.setEnd(booking.getEnd());
        bookingResponse.setStatus(booking.getStatus());
        bookingResponse.setApproved(booking.getApproved() != null ? booking.getApproved() : null);

        return bookingResponse;
    }
}
