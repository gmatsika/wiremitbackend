package com.gmatsika.auth.response;

import lombok.Builder;

@Builder
public record UserValidationResponse(
        String id,
        String email,
        String name,
        boolean active
) {}
