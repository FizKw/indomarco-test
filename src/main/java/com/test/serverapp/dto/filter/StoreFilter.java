package com.test.serverapp.dto.filter;

public record StoreFilter(
        String keyword,
        String province,
        Boolean active,
        Long branchId
) {
}