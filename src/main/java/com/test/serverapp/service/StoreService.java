package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.dto.request.StoreRequest;
import com.test.serverapp.dto.response.StoreResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.StoreMapper;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Store;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.StoreRepository;
import com.test.serverapp.repository.specification.StoreSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final StoreMapper storeMapper;

    @Transactional(readOnly = true)
    public PageResponse<StoreResponse> getAll(StoreFilter filter, Pageable pageable) {
        return PageResponse.of(storeRepository
                .findAll(StoreSpecification.from(filter), pageable)
                .map(storeMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public StoreResponse getById(Long id) {
        return storeMapper.toResponse(find(id));
    }

    @Transactional
    public StoreResponse create(StoreRequest request) {
        if (storeRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Store code already exists: " + request.code());
        }

        Store store = storeMapper.toEntity(request);
        store.setBranch(findBranch(request.branchId()));
        return storeMapper.toResponse(storeRepository.save(store));
    }

    @Transactional
    public StoreResponse update(Long id, StoreRequest request) {
        Store store = find(id);
        if (storeRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new DataConflictException("Store code already exists: " + request.code());
        }

        storeMapper.updateEntity(request, store);
        store.setBranch(findBranch(request.branchId()));
        return storeMapper.toResponse(storeRepository.save(store));
    }

    @Transactional
    public void delete(Long id) {
        storeRepository.delete(find(id));
    }

    private Store find(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Store not found: " + id));
    }

    private Branch findBranch(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Branch not found: " + id));
    }
}
