package com.test.serverapp.controller;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.dto.request.StoreRequest;
import com.test.serverapp.dto.request.WhitelistStoresRequest;
import com.test.serverapp.dto.response.StoreResponse;
import com.test.serverapp.security.UserPrincipal;
import com.test.serverapp.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('GET:STORES')")
    public PageResponse<StoreResponse> getAll(
            @ModelAttribute StoreFilter filter,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return storeService.getAll(filter, principal.id(), pageable);
    }

    @GetMapping("/whitelist")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('GET:STORES')")
    public PageResponse<StoreResponse> getWhitelist(
            @ModelAttribute StoreFilter filter,
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return storeService.getWhitelist(filter, principal.id(), pageable);
    }


    @PutMapping("/whitelist")
    @PreAuthorize("hasAuthority('UPDATE:STORE')")
    @ResponseStatus(HttpStatus.OK)
    public List<StoreResponse> updateWhitelist(@AuthenticationPrincipal UserPrincipal principal,
                                               @Valid @RequestBody WhitelistStoresRequest request) {
        return storeService.updateWhitelist(principal, request.storeIds());
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('GET:STORE')")
    public StoreResponse getById(@PathVariable Long id,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        return storeService.getById(id, principal.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CREATE:STORE')")
    public StoreResponse create(
            @Valid @RequestBody StoreRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return storeService.create(request, principal);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('UPDATE:STORE')")
    public StoreResponse update(
            @PathVariable Long id,
            @Valid @RequestBody StoreRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return storeService.update(id, request, principal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('DELETE:STORE')")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        storeService.delete(id, principal);
    }
}
