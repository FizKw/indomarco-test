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
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final StoreMapper storeMapper;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponse<StoreResponse> getAll(StoreFilter filter, Long userId, Pageable pageable) {
        return PageResponse.of(storeRepository
                .findAll(StoreSpecification.from(filter, userId), pageable)
                .map(store -> storeMapper.toResponse(store, false)));
    }

    @Transactional(readOnly = true)
    public PageResponse<StoreResponse> getWhitelist(StoreFilter filter, Long userId, Pageable pageable) {
        return PageResponse.of(storeRepository
                .findAll(StoreSpecification.whitelist(filter, userId), pageable)
                .map(store -> storeMapper.toResponse(store, true)));
    }

    @Transactional(readOnly = true)
    public StoreResponse getById(Long id, Long userId) {
        return storeMapper.toResponse(find(id), whitelistedIds(userId, List.of(id)).contains(id));
    }

    @Transactional
    public StoreResponse create(StoreRequest request, UserPrincipal principal) {
        if (storeRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Store code already exists: " + request.code());
        }

        Store store = storeMapper.toEntity(request);
        store.setActive(request.active() == null || request.active());
        store.setCreatedAt(LocalDateTime.now());
        store.setCreatedBy(userRepository.getReferenceById(principal.id()));
        store.setBranch(findBranch(request.branchId()));

        StoreResponse response = storeMapper.toResponse(storeRepository.save(store));
        auditService.record(AuditService.STORE, response.id(), AuditService.CREATE, response, principal);
        return response;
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
        if (request.active() != null) {
            store.setActive(request.active());
        }
        store.setUpdatedAt(LocalDateTime.now());
        store.setUpdatedBy(userRepository.getReferenceById(principal.id()));
        store.setBranch(findBranch(request.branchId()));

        Store saved = storeRepository.saveAndFlush(store);
        StoreResponse response = storeMapper.toResponse(saved,
                whitelistedIds(principal.id(), List.of(saved.getId())).contains(saved.getId()));
        auditService.record(AuditService.STORE, response.id(), AuditService.UPDATE, response, principal);
        return response;
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        try {
            Store store = storeRepository.findLockingPessimisticById(id)
                    .filter(Store::isActive)
                    .orElseThrow(
                    () -> new DataNotFoundException("Store not found: " + id)
            );

            StoreResponse snapshot = storeMapper.toResponse(store);
            store.setUpdatedAt(LocalDateTime.now());
            store.setUpdatedBy(userRepository.getReferenceById(principal.id()));
            storeRepository.saveAndFlush(store);
            storeRepository.delete(store);
            auditService.record(AuditService.STORE, id, AuditService.DELETE, snapshot, principal);
        } catch (PessimisticLockException e) {
            throw new DataLockException("Data is currently being processed by another request, please try again");
        }
    }

    @Transactional
    public List<StoreResponse> updateWhitelist(UserPrincipal principal, List<Long> storeIds) {
        List<Long> ids = storeIds.stream().filter(Objects::nonNull).distinct().toList();
        Set<Store> stores = new HashSet<>(storeRepository.findAllByIdInAndActiveTrue(ids));

        Set<Long> found = new HashSet<>();
        stores.forEach(store -> found.add(store.getId()));
        List<Long> missing = ids.stream().filter(id -> !found.contains(id)).toList();
        if (!missing.isEmpty()) {
            throw new DataNotFoundException("Store not found: " + missing);
        }

        User user = findUser(principal.id());
        user.getWhitelistedStores().clear();
        user.getWhitelistedStores().addAll(stores);

        auditService.record(AuditService.USER_WHITELIST, user.getId(), AuditService.UPDATE, ids, principal);

        return stores.stream()
                .sorted(Comparator.comparing(Store::getId))
                .map(store -> storeMapper.toResponse(store, true))
                .toList();
    }

    private Set<Long> whitelistedIds(Long userId, Collection<Long> storeIds) {
        if (storeIds.isEmpty()) {
            return Set.of();
        }
        return storeRepository.findWhitelistedStoreIds(userId, storeIds);
    }

    private Store find(Long id) {
        return storeRepository.findById(id)
                .filter(Store::isActive)
                .orElseThrow(() -> new DataNotFoundException("Store not found: " + id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("User not found: " + id));
    }

    private Branch findBranch(Long id) {
        return branchRepository.findById(id)
                .filter(Branch::isActive)
                .orElseThrow(() -> new DataNotFoundException("Branch not found: " + id));
    }
}
