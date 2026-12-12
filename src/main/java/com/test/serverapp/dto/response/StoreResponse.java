package com.test.serverapp.dto.response;

public record StoreResponse(
        Long id,
        String code,
        String name,
        Long branchId,
        String branchName,
        boolean whitelisted,
        boolean active,
        Long version
) {
}
