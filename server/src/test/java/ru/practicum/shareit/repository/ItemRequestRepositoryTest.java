package ru.practicum.shareit.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ItemRequestRepositoryTest {

    @Autowired
    private ItemRequestRepository requestRepository;

    @Autowired
    private UserDbRepository userRepository;

    private User first;
    private User second;

    @BeforeEach
    void setUp() {
        first = new User();
        first.setName("Иван");
        first.setEmail("ivan@mail.ru");
        first = userRepository.save(first);

        second = new User();
        second.setName("Пётр");
        second.setEmail("petr@mail.ru");
        second = userRepository.save(second);

        requestRepository.save(newRequest("Нужна дрель", first, LocalDateTime.now().minusDays(2)));
        requestRepository.save(newRequest("Нужна приставка", first, LocalDateTime.now().minusDays(1)));
        requestRepository.save(newRequest("Нужен проектор", second, LocalDateTime.now().minusHours(1)));
    }

    @Test
    @DisplayName("Свои запросы возвращаются новыми первыми")
    void findAllByRequestorIdOrderByCreatedDesc_returnsOwnRequestsNewestFirst() {
        List<ItemRequestModel> result = requestRepository
                .findAllByRequestorIdOrderByCreatedDesc(first.getId());

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getDescription()).isEqualTo("Нужна приставка");
        assertThat(result.get(1).getDescription()).isEqualTo("Нужна дрель");
    }

    @Test
    @DisplayName("Свои запросы отсутствуют — пустой список")
    void findAllByRequestorIdOrderByCreatedDesc_empty() {
        User stranger = new User();
        stranger.setName("Мария");
        stranger.setEmail("maria@mail.ru");
        stranger = userRepository.save(stranger);

        assertThat(requestRepository.findAllByRequestorIdOrderByCreatedDesc(stranger.getId())).isEmpty();
    }

    @Test
    @DisplayName("Чужие запросы возвращаются без своих, новыми первыми")
    void findAllByRequestorIdNotOrderByCreatedDesc_excludesOwn() {
        List<ItemRequestModel> result = requestRepository
                .findAllByRequestorIdNotOrderByCreatedDesc(second.getId());

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ItemRequestModel::getDescription)
                .containsExactly("Нужна приставка", "Нужна дрель");
    }

    @Test
    @DisplayName("Чужих запросов у нового пользователя нет — возвращаются все чужие")
    void findAllByRequestorIdNotOrderByCreatedDesc_empty() {
        User stranger = new User();
        stranger.setName("Мария");
        stranger.setEmail("maria@mail.ru");
        stranger = userRepository.save(stranger);

        List<ItemRequestModel> result = requestRepository
                .findAllByRequestorIdNotOrderByCreatedDesc(stranger.getId());

        assertThat(result).hasSize(3);
    }

    private ItemRequestModel newRequest(String description, User requestor, LocalDateTime created) {
        ItemRequestModel request = new ItemRequestModel();
        request.setDescription(description);
        request.setRequestor(requestor);
        request.setCreated(created);
        return request;
    }
}
