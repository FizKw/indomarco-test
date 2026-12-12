package com.test.serverapp.dto.response;

public record WhitelistStoreResponse(
        Long id,
        Long storeId,
        String storeCode,
        String storeName
) {
}
