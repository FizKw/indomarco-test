package com.test.serverapp.controller;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.ProvinceFilter;
import com.test.serverapp.dto.request.ProvinceRequest;
import com.test.serverapp.dto.response.ProvinceResponse;
import com.test.serverapp.security.UserPrincipal;
import com.test.serverapp.service.ProvinceService;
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

@RestController
@RequestMapping("/api/province")
@RequiredArgsConstructor
public class ProvinceController {

    private final ProvinceService provinceService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('GET:PROVINCES')")
    public PageResponse<ProvinceResponse> getAll(
            @ModelAttribute ProvinceFilter filter,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return provinceService.getAll(filter, pageable);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('GET:PROVINCE')")
    public ProvinceResponse getById(@PathVariable Long id) {
        return provinceService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CREATE:PROVINCE')")
    public ProvinceResponse create(
            @Valid @RequestBody ProvinceRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return provinceService.create(request, principal);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAuthority('UPDATE:PROVINCE')")
    public ProvinceResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ProvinceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return provinceService.update(id, request, principal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('DELETE:PROVINCE')")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        provinceService.delete(id, principal);
    }
}
