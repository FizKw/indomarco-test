package com.test.serverapp.dto.response;

public record BranchResponse(
        Long id,
        String code,
        String name,
        Long provinceId,
        String provinceName,
        boolean active,
        Long version
) {
}
