package ru.practicum.shareit.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.request.dto.ItemRequestDtoRequest;
import ru.practicum.shareit.request.dto.ItemRequestDtoResponse;
import ru.practicum.shareit.request.model.ItemRequestModel;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.request.service.ItemRequestServiceImpl;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemRequestServiceImplTest {

    @Mock
    private ItemRequestRepository itemRequestRepository;

    @Mock
    private UserService userService;

    @Mock
    private ItemService itemService;

    @InjectMocks
    private ItemRequestServiceImpl requestService;

    private User requestor;
    private ItemRequestModel request;
    private Item item;
    private User owner;

    @BeforeEach
    void setUp() {
        requestor = new User();
        requestor.setId(6L);
        requestor.setName("Пётр");
        requestor.setEmail("petr@mail.ru");

        owner = new User();
        owner.setId(1L);
        owner.setName("Иван");
        owner.setEmail("ivan@mail.ru");

        request = new ItemRequestModel();
        request.setId(2L);
        request.setDescription("Нужна дрель");
        request.setRequestor(requestor);
        request.setCreated(LocalDateTime.of(2026, 12, 5, 12, 0));

        item = new Item();
        item.setId(1L);
        item.setName("Дрель");
        item.setDescription("Аккумуляторная");
        item.setAvailable(true);
        item.setOwner(owner);
        item.setRequest(request);
    }

    private ItemRequestDtoRequest requestDto() {
        ItemRequestDtoRequest dto = new ItemRequestDtoRequest();
        dto.setDescription("Нужна дрель");
        return dto;
    }

    @Test
    @DisplayName("Создание запроса вещи: сохраняет и возвращает ответ")
    void create_ok() {
        when(userService.getEntityById(6L)).thenReturn(requestor);
        when(itemRequestRepository.save(any(ItemRequestModel.class))).thenReturn(request);

        ItemRequestDtoResponse response = requestService.create(requestDto(), 6L);

        assertThat(response.getId()).isEqualTo(2L);
        assertThat(response.getDescription()).isEqualTo("Нужна дрель");
        verify(itemRequestRepository).save(any(ItemRequestModel.class));
    }

    @Test
    @DisplayName("Создание запроса: несуществующий пользователь выбрасывает NotFoundException")
    void create_userNotFound_throws() {
        when(userService.getEntityById(99L)).thenThrow(new NotFoundException("Пользователя не существует"));

        assertThatThrownBy(() -> requestService.create(requestDto(), 99L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(itemRequestRepository);
    }

    @Test
    @DisplayName("Список своих запросов: возвращает запросы с вещами")
    void getAllOwn_ok() {
        when(itemRequestRepository.findAllByRequestorIdOrderByCreatedDesc(6L)).thenReturn(List.of(request));
        when(itemService.findAllByRequestIdIn(List.of(2L))).thenReturn(List.of(item));

        List<ItemRequestDtoResponse> result = requestService.getAllOwn(6L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(2L);
        assertThat(result.get(0).getItems()).hasSize(1);
        assertThat(result.get(0).getItems().get(0).getName()).isEqualTo("Дрель");
    }

    @Test
    @DisplayName("Список своих запросов: пустой список возвращается без обращения к вещам")
    void getAllOwn_empty_returnsEmptyList() {
        when(itemRequestRepository.findAllByRequestorIdOrderByCreatedDesc(6L)).thenReturn(List.of());

        List<ItemRequestDtoResponse> result = requestService.getAllOwn(6L);

        assertThat(result).isEmpty();
        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("Список запросов: несуществующий пользователь выбрасывает NotFoundException")
    void getAllOwn_userNotFound_throws() {
        doThrow(new NotFoundException("Пользователя не существует"))
                .when(userService).existsById(99L);

        assertThatThrownBy(() -> requestService.getAllOwn(99L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(itemRequestRepository);
    }

    @Test
    @DisplayName("Общий список запросов: исключает запросы самого пользователя")
    void getAll_excludesOwnRequests() {
        when(itemRequestRepository.findAllByRequestorIdNotOrderByCreatedDesc(6L)).thenReturn(List.of(request));
        when(itemService.findAllByRequestIdIn(List.of(2L))).thenReturn(List.of(item));

        List<ItemRequestDtoResponse> result = requestService.getAll(6L);

        assertThat(result).hasSize(1);
        verify(itemRequestRepository).findAllByRequestorIdNotOrderByCreatedDesc(6L);
    }

    @Test
    @DisplayName("Общий список запросов: у запроса без вещей список items пустой")
    void getAll_requestWithoutItems_emptyItems() {
        when(itemRequestRepository.findAllByRequestorIdNotOrderByCreatedDesc(6L)).thenReturn(List.of(request));
        when(itemService.findAllByRequestIdIn(List.of(2L))).thenReturn(List.of());

        List<ItemRequestDtoResponse> result = requestService.getAll(6L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getItems()).isEmpty();
    }

    @Test
    @DisplayName("Общий список запросов: несуществующий пользователь выбрасывает NotFoundException")
    void getAll_userNotFound_throws() {
        doThrow(new NotFoundException("Пользователя не существует"))
                .when(userService).existsById(99L);

        assertThatThrownBy(() -> requestService.getAll(99L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(itemRequestRepository);
    }

    @Test
    @DisplayName("Получение запроса по id возвращает данные с вещами")
    void getById_ok() {
        when(itemRequestRepository.findById(2L)).thenReturn(Optional.of(request));
        when(itemService.findAllByRequestId(2L)).thenReturn(List.of(item));

        ItemRequestDtoResponse response = requestService.getById(2L, 6L);

        assertThat(response.getId()).isEqualTo(2L);
        assertThat(response.getDescription()).isEqualTo("Нужна дрель");
        assertThat(response.getItems()).hasSize(1);
    }

    @Test
    @DisplayName("Получение несуществующего запроса выбрасывает NotFoundException")
    void getById_notFound_throws() {
        when(itemRequestRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> requestService.getById(99L, 6L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(itemService);
    }

    @Test
    @DisplayName("Получение запроса по id: несуществующий пользователь выбрасывает NotFoundException")
    void getById_userNotFound_throws() {
        doThrow(new NotFoundException("Пользователя не существует"))
                .when(userService).existsById(99L);

        assertThatThrownBy(() -> requestService.getById(2L, 99L))
                .isInstanceOf(NotFoundException.class);
        verifyNoInteractions(itemRequestRepository, itemService);
    }
}
