package ru.practicum.shareit.request.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.shareit.request.model.ItemRequestModel;

import java.util.List;

public interface ItemRequestRepository extends JpaRepository<ItemRequestModel, Long> {

    List<ItemRequestModel> findAllByRequestorIdOrderByCreatedDesc(Long requestorId);

    List<ItemRequestModel> findAllByRequestorIdNotOrderByCreatedDesc(Long requestorId);
}
