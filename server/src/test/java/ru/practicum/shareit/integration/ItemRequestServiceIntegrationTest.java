package ru.practicum.shareit.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.item.dto.ItemShortResponse;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemDbRepository;
import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;
import ru.practicum.shareit.request.mapper.ItemRequestMapper;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.request.service.ItemRequestService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserDbRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemRequestServiceIntegrationTest {

    @Autowired
    private ItemRequestService itemRequestService;
    @Autowired
    private ItemRequestRepository itemRequestRepository;
    @Autowired
    private UserDbRepository userRepository;
    @Autowired
    private ItemDbRepository itemRepository;

    private User requestor;
    private User otherUser;

    @BeforeEach
    void setUp() {
        requestor = userRepository.save(user("requestor"));
        otherUser = userRepository.save(user("other"));
    }

    @Test
    @DisplayName("create: запрос сохраняется в БД с автором")
    void create_savesRequest() {
        ItemRequestDtoResponse response = itemRequestService.create(dtoRequest("Нужна дрель"), requestor.getId());

        assertThat(response.getId()).isNotNull();
        assertThat(response.getDescription()).isEqualTo("Нужна дрель");

        ItemRequestModel stored = itemRequestRepository.findById(response.getId()).orElseThrow();
        assertThat(stored.getRequestor().getId()).isEqualTo(requestor.getId());
    }

    @Test
    @DisplayName("getAllOwn: возвращает только свои запросы с добавленными вещами, новые раньше старых")
    void getAllOwn_returnsOwnRequestsWithItems() {
        ItemRequestModel old = itemRequestRepository.save(
                ItemRequestMapper.mapToEntity(dtoRequest("Старый запрос"), requestor));
        ItemRequestModel fresh = itemRequestRepository.save(
                ItemRequestMapper.mapToEntity(dtoRequest("Свежий запрос"), requestor));

        itemRequestRepository.save(ItemRequestMapper.mapToEntity(dtoRequest("Чужой запрос"), otherUser));

        savedItem("Дрель", old, otherUser);
        savedItem("Перфоратор", old, otherUser);

        List<ItemRequestDtoResponse> responses = itemRequestService.getAllOwn(requestor.getId());

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getId()).isEqualTo(fresh.getId());
        assertThat(responses.get(1).getId()).isEqualTo(old.getId());
        assertThat(responses.get(1).getItems()).hasSize(2);
        assertThat(responses.get(1).getItems()).extracting(ItemShortResponse::getName)
                .containsExactlyInAnyOrder("Дрель", "Перфоратор");
        assertThat(responses.get(0).getItems()).isEmpty();
    }

    @Test
    @DisplayName("getAllOwn: у пользователя нет запросов — пустой список")
    void getAllOwn_emptyList() {
        assertThat(itemRequestService.getAllOwn(requestor.getId())).isEmpty();
    }

    @Test
    @DisplayName("getAll: возвращает чужие запросы, свои — исключены")
    void getAll_excludesOwnRequests() {
        itemRequestRepository.save(ItemRequestMapper.mapToEntity(dtoRequest("Мой запрос"), requestor));
        ItemRequestModel foreign = itemRequestRepository.save(
                ItemRequestMapper.mapToEntity(dtoRequest("Чужой запрос"), otherUser));
        savedItem("Пила", foreign, requestor);

        List<ItemRequestDtoResponse> responses = itemRequestService.getAll(requestor.getId());

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getId()).isEqualTo(foreign.getId());
        assertThat(responses.get(0).getItems()).hasSize(1);
        assertThat(responses.get(0).getItems().get(0).getName()).isEqualTo("Пила");
    }

    @Test
    @DisplayName("getById: возвращает запрос с добавленными к нему вещами")
    void getById_returnsRequestWithItems() {
        ItemRequestModel saved = itemRequestRepository.save(
                ItemRequestMapper.mapToEntity(dtoRequest("Нужна тележка"), requestor));
        savedItem("Тележка", saved, otherUser);
        savedItem("Тачка", saved, otherUser);

        ItemRequestDtoResponse response = itemRequestService.getById(saved.getId(), otherUser.getId());

        assertThat(response.getId()).isEqualTo(saved.getId());
        assertThat(response.getItems()).hasSize(2);
        assertThat(response.getItems()).extracting(ItemShortResponse::getName)
                .containsExactlyInAnyOrder("Тележка", "Тачка");
    }

    private User user(String suffix) {
        User user = new User();
        user.setName("User " + suffix);
        user.setEmail(suffix + "@mail.ru");
        return user;
    }

    private ItemRequestDtoRequest dtoRequest(String description) {
        ItemRequestDtoRequest request = new ItemRequestDtoRequest();
        request.setDescription(description);
        return request;
    }

    private Item savedItem(String name, ItemRequestModel request, User owner) {
        Item item = new Item();
        item.setName(name);
        item.setDescription(name + " описание");
        item.setAvailable(true);
        item.setOwner(owner);
        item.setRequest(request);
        return itemRepository.save(item);
    }
}
