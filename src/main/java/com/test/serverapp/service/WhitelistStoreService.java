package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.request.WhitelistStoreRequest;
import com.test.serverapp.dto.response.WhitelistStoreResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.WhitelistStoreMapper;
import com.test.serverapp.model.Store;
import com.test.serverapp.model.WhitelistStore;
import com.test.serverapp.repository.StoreRepository;
import com.test.serverapp.repository.WhitelistStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WhitelistStoreService {

    private final WhitelistStoreRepository whitelistStoreRepository;
    private final StoreRepository storeRepository;
    private final WhitelistStoreMapper whitelistStoreMapper;

    @Transactional(readOnly = true)
    public PageResponse<WhitelistStoreResponse> getAll(Pageable pageable) {
        return PageResponse.of(whitelistStoreRepository.findAll(pageable)
                .map(whitelistStoreMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public WhitelistStoreResponse getById(Long id) {
        return whitelistStoreMapper.toResponse(find(id));
    }

    @Transactional
    public WhitelistStoreResponse create(WhitelistStoreRequest request) {
        if (whitelistStoreRepository.existsByStoreId(request.storeId())) {
            throw new DataConflictException("Store is already whitelisted: " + request.storeId());
        }

        WhitelistStore whitelistStore = new WhitelistStore();
        whitelistStore.setStore(findStore(request.storeId()));
        return whitelistStoreMapper.toResponse(whitelistStoreRepository.save(whitelistStore));
    }

    @Transactional
    public WhitelistStoreResponse update(Long id, WhitelistStoreRequest request) {
        WhitelistStore whitelistStore = find(id);
        if (whitelistStoreRepository.existsByStoreIdAndIdNot(request.storeId(), id)) {
            throw new DataConflictException("Store is already whitelisted: " + request.storeId());
        }

        whitelistStore.setStore(findStore(request.storeId()));
        return whitelistStoreMapper.toResponse(whitelistStoreRepository.save(whitelistStore));
    }

    @Transactional
    public void delete(Long id) {
        whitelistStoreRepository.delete(find(id));
    }

    private WhitelistStore find(Long id) {
        return whitelistStoreRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Whitelist store not found: " + id));
    }

    private Store findStore(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Store not found: " + id));
    }
}
