package ru.practicum.shareit.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ItemDbRepositoryTest {

    @Autowired
    private ItemDbRepository itemRepository;

    @Autowired
    private UserDbRepository userRepository;

    @Autowired
    private ItemRequestRepository requestRepository;

    private User owner;
    private ItemRequestModel drillRequest;
    private ItemRequestModel sawRequest;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setName("Иван");
        owner.setEmail("ivan@mail.ru");
        owner = userRepository.save(owner);

        itemRepository.save(newItem("Дрель", "Мощная дрель для стен", true));
        itemRepository.save(newItem("Пила", "Аккумуляторная пила", true));
        itemRepository.save(newItem("Лопата", "Совковая лопата", false));

        drillRequest = newRequest("Нужна дрель", owner);
        drillRequest = requestRepository.save(drillRequest);
        sawRequest = newRequest("Нужна пила", owner);
        sawRequest = requestRepository.save(sawRequest);

        itemRepository.save(withRequest("Перфоратор", "Мощный перфоратор", true, drillRequest));
        itemRepository.save(withRequest("Набор свёрл", "Свёрла по бетону", true, drillRequest));
        itemRepository.save(withRequest("Запасная пила", "Пила для бруса", true, sawRequest));
    }

    private Item withRequest(String name, String description, boolean available, ItemRequestModel request) {
        Item item = newItem(name, description, available);
        item.setRequest(request);
        return item;
    }

    private ItemRequestModel newRequest(String description, User requestor) {
        ItemRequestModel request = new ItemRequestModel();
        request.setDescription(description);
        request.setRequestor(requestor);
        request.setCreated(LocalDateTime.now().minusDays(1));
        return request;
    }

    @Test
    @DisplayName("Вещи владельца возвращаются все")
    void findAllByOwnerId_returnsAllOwnerItems() {
        List<Item> result = itemRepository.findAllByOwnerId(owner.getId());

        assertThat(result).hasSize(6);
        assertThat(result).allMatch(i -> i.getOwner().getId().equals(owner.getId()));
    }

    @Test
    @DisplayName("У пользователя без вещей — пустой список")
    void findAllByOwnerId_empty() {
        User stranger = new User();
        stranger.setName("Мария");
        stranger.setEmail("maria@mail.ru");
        stranger = userRepository.save(stranger);

        assertThat(itemRepository.findAllByOwnerId(stranger.getId())).isEmpty();
    }

    @Test
    @DisplayName("Поиск находит и по названию, и по описанию, без учёта регистра")
    void search_findsByNameAndDescription_caseInsensitive() {
        List<Item> byName = itemRepository.search("пила");
        assertThat(byName).extracting(Item::getName)
                .containsExactlyInAnyOrder("Пила", "Запасная пила");

        List<Item> byDescription = itemRepository.search("аккумуляторная");
        assertThat(byDescription).hasSize(1);
        assertThat(byDescription.get(0).getName()).isEqualTo("Пила");

        List<Item> upper = itemRepository.search("ДРЕЛЬ");
        assertThat(upper).hasSize(1);
        assertThat(upper.get(0).getName()).isEqualTo("Дрель");
    }


    @Test
    @DisplayName("Поиск не возвращает недоступные вещи")
    void search_excludesUnavailableItems() {
        List<Item> result = itemRepository.search("лопата");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Поиск по несуществующему тексту — пустой список")
    void search_noMatch() {
        assertThat(itemRepository.search("несуществующая вещь")).isEmpty();
    }

    @Test
    @DisplayName("Вещи по списку id запросов возвращаются только эти и все")
    void findAllByRequestIdIn_returnsItemsOfRequests() {
        List<Item> result = itemRepository
                .findAllByRequestIdIn(List.of(drillRequest.getId(), sawRequest.getId()));

        assertThat(result).hasSize(3);
        assertThat(result).extracting(Item::getName)
                .containsExactlyInAnyOrder("Перфоратор", "Набор свёрл", "Запасная пила");
    }

    @Test
    @DisplayName("По чужому id запроса — пустой список")
    void findAllByRequestIdIn_unknownId() {
        assertThat(itemRepository.findAllByRequestIdIn(List.of(999L))).isEmpty();
    }

    @Test
    @DisplayName("Вещи одного запроса возвращаются")
    void findAllByRequestId_returnsItemsOfRequest() {
        List<Item> result = itemRepository.findAllByRequestId(drillRequest.getId());

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Item::getName)
                .containsExactlyInAnyOrder("Перфоратор", "Набор свёрл");
    }

    @Test
    @DisplayName("У запроса без вещей — пустой список")
    void findAllByRequestId_empty() {
        ItemRequestModel emptyRequest = requestRepository.save(newRequest("Нужен микроскоп", owner));

        assertThat(itemRepository.findAllByRequestId(emptyRequest.getId())).isEmpty();
    }

    private Item newItem(String name, String description, boolean available) {
        Item item = new Item();
        item.setName(name);
        item.setDescription(description);
        item.setAvailable(available);
        item.setOwner(owner);
        return item;
    }
}
