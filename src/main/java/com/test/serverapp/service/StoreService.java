package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.dto.request.StoreRequest;
import com.test.serverapp.dto.response.StoreResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataLockException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.StoreMapper;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Store;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.StoreRepository;
import com.test.serverapp.repository.UserRepository;
import com.test.serverapp.repository.specification.StoreSpecification;
import com.test.serverapp.security.UserPrincipal;
import jakarta.persistence.PessimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final StoreMapper storeMapper;

    @Transactional(readOnly = true)
    public PageResponse<StoreResponse> getAll(StoreFilter filter, Long userId, Pageable pageable) {
        return PageResponse.of(storeRepository
                .findAll(StoreSpecification.from(filter, userId), pageable)
                .map(storeMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public StoreResponse getById(Long id) {
        return storeMapper.toResponse(find(id));
    }

    @Transactional
    public StoreResponse create(StoreRequest request, UserPrincipal principal) {
        if (storeRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Store code already exists: " + request.code());
        }

        Store store = storeMapper.toEntity(request);
        store.setCreatedAt(LocalDateTime.now());
        store.setCreatedBy(userRepository.getReferenceById(principal.id()));
        store.setBranch(findBranch(request.branchId()));

        return storeMapper.toResponse(storeRepository.save(store));
    }

    @Transactional
    public StoreResponse update(Long id, StoreRequest request, UserPrincipal principal) {
        Store store = find(id);
        if (storeRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new DataConflictException("Store code already exists: " + request.code());
        }

        if (!store.getVersion().equals(request.version())) {
            throw new DataLockException("Store version mismatch: " + request.version());
        }

        storeMapper.updateEntity(request, store);
        store.setUpdatedAt(LocalDateTime.now());
        store.setUpdatedBy(userRepository.getReferenceById(principal.id()));
        store.setBranch(findBranch(request.branchId()));
        return storeMapper.toResponse(storeRepository.saveAndFlush(store));
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        try {
            Store store = storeRepository.findLockingPessimisticById(id).orElseThrow(
                    () -> new DataNotFoundException("Store not found: " + id)
            );

            store.setUpdatedAt(LocalDateTime.now());
            store.setUpdatedBy(userRepository.getReferenceById(principal.id()));
            storeRepository.saveAndFlush(store);
            storeRepository.delete(store);
        } catch (PessimisticLockException e) {
            throw new DataLockException("Data is currently being processed by another request, please try again");
        }
    }

    @Transactional
    public void updateWhitelist(Long userId, List<Long> storeIds) {
        User user = findUser(userId);
        Set<Store> stores = new HashSet<>(storeRepository.findAllById(storeIds));

        List<Long> missing = storeIds.stream()
                .filter(id -> stores.stream().noneMatch(store -> store.getId().equals(id)))
                .toList();
        if (!missing.isEmpty()) {
            throw new DataNotFoundException("Store not found: " + missing);
        }

        user.getWhitelistedStores().clear();
        user.getWhitelistedStores().addAll(stores);
    }

    private Store find(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Store not found: " + id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("User not found: " + id));
    }

    private Branch findBranch(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Branch not found: " + id));
    }
}
