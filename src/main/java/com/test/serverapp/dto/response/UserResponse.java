package com.test.serverapp.dto.response;

import java.util.List;

public record UserResponse(
        Long id,
        String name,
        String email,
        List<String> roles
) {
}
