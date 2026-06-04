package com.ziyo.finance.dto.response;

import com.ziyo.finance.enums.Role;

public record LoginResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        String token,
        String message
) {
}
