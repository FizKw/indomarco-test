package com.test.serverapp.controller;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.request.WhitelistStoreRequest;
import com.test.serverapp.dto.response.WhitelistStoreResponse;
import com.test.serverapp.service.WhitelistStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/whitelist-stores")
@RequiredArgsConstructor
public class WhitelistStoreController {

    private final WhitelistStoreService whitelistStoreService;

    @GetMapping
    @PreAuthorize("hasAuthority('GET:WHITELIST_STORES')")
    public PageResponse<WhitelistStoreResponse> getAll(@PageableDefault(size = 20) Pageable pageable) {
        return whitelistStoreService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('GET:WHITELIST_STORE')")
    public WhitelistStoreResponse getById(@PathVariable Long id) {
        return whitelistStoreService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CREATE:WHITELIST_STORE')")
    public WhitelistStoreResponse create(@Valid @RequestBody WhitelistStoreRequest request) {
        return whitelistStoreService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE:WHITELIST_STORE')")
    public WhitelistStoreResponse update(@PathVariable Long id,
                                         @Valid @RequestBody WhitelistStoreRequest request) {
        return whitelistStoreService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('DELETE:WHITELIST_STORE')")
    public void delete(@PathVariable Long id) {
        whitelistStoreService.delete(id);
    }
}
