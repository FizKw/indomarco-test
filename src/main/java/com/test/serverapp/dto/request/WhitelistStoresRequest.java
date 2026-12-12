package com.test.serverapp.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record WhitelistStoresRequest(
        @NotNull(message = "Store IDs are required")
        List<@NotNull(message = "Store ID must not be null") Long> storeIds
) {
}
