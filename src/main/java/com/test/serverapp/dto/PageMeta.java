package com.test.serverapp.dto;

import org.springframework.data.domain.Page;

public record PageMeta(
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
    public static PageMeta of(Page<?> page) {
        return new PageMeta(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
