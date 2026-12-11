package ru.practicum.shareit.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            select b from Booking b
            where b.booker.id = :userId
            order by b.start desc
            """)
    List<Booking> findAllByBooker(@Param("userId") Long userId);

    @Query("""
            select b from Booking b
            where b.booker.id = :userId
            and b.start <= :now and b.end >= :now
            order by b.start desc
            """)
    List<Booking> findCurrentByBooker(@Param("userId") Long userId,
                                      @Param("now") LocalDateTime now);

    @Query("""
            select b from Booking b
            where b.booker.id = :userId
            and b.end < :now
            order by b.start desc
            """)
    List<Booking> findPastByBooker(@Param("userId") Long userId,
                                   @Param("now") LocalDateTime now);

    @Query("""
            select b from Booking b
            where b.booker.id = :userId
            and b.start > :now
            order by b.start desc
            """)
    List<Booking> findFutureByBooker(@Param("userId") Long userId,
                                     @Param("now") LocalDateTime now);

    List<Booking> findByBookerIdAndStatusOrderByStartDesc(Long userId,
                                                          BookingStatus status);

    @Query("""
            select b from Booking b
            where b.item.id in :itemIds and b.status = 'APPROVED'
            and b.start <= :now
            order by b.item.id, b.start desc
        """)
    List<Booking> findAllByItemIds(@Param("itemIds") List<Long> itemIds, @Param("now") LocalDateTime now);

    @Query("""
            select b from Booking b
            where b.item.id in :itemIds and b.status = 'APPROVED'
            and b.start > :now
            order by b.item.id, b.start asc
        """)
    List<Booking> findAllByItemIdsFuture(@Param("itemIds") List<Long> itemIds, @Param("now") LocalDateTime now);

    @Query("""
            select b from Booking b
            where b.booker.id = :userId and b.item.id = :itemId
            and b.status = ru.practicum.shareit.booking.model.BookingStatus.APPROVED
            and b.end < :now""")
    List<Booking> findFinishedApprovedByBookerAndItem(@Param("userId") Long userId,
                                                      @Param("itemId") Long itemId,
                                                      @Param("now") LocalDateTime now);
}

