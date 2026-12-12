package com.test.serverapp.dto.filter;

public record StoreFilter(
        String keyword,
        Boolean whitelisted
) {
}
