package com.test.serverapp.dto.request;

import jakarta.validation.constraints.NotNull;

public record WhitelistStoreRequest(
        @NotNull(message = "Store ID is required") Long storeId
) {
}
