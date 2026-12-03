package ru.practicum.shareit.booking.service.strategy;

import org.springframework.stereotype.Component;
import ru.practicum.shareit.booking.model.BookingState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BookingStateFetchStrategyContext {

    private final Map<BookingState, BookingStateFetchStrategy> strategyMap = new HashMap<>();

    public BookingStateFetchStrategyContext(List<BookingStateFetchStrategy> strategies) {
        for (BookingStateFetchStrategy strategy : strategies) {
            strategyMap.put(strategy.getState(), strategy);
        }
    }

    public BookingStateFetchStrategy getStrategy(BookingState state) {
        BookingStateFetchStrategy strategy = strategyMap.get(state);

        if (strategy == null) {
            throw new IllegalArgumentException("Неизвестное состояние: " + state);
        }

        return strategy;
    }
}
