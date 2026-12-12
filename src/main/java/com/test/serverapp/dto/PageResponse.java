package com.test.serverapp.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * The only response wrapper in the API. Lists carry their pagination metadata
 * here so that every list endpoint has the same shape.
 */
public record PageResponse<T>(List<T> content, PageMeta page) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page.getContent(), PageMeta.of(page));
    }
}
