package com.test.serverapp.dto.response;

import java.util.List;

public record ProvinceResponse(
        Long id,
        String code,
        String name,
        Long version
) {
}
