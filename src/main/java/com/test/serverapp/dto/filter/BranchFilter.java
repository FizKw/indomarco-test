package com.test.serverapp.dto.filter;

public record BranchFilter(
        String keyword,
        Boolean active,
        Long provinceId
) {
}
