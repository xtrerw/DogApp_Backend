package com.tunkbook.dogapp.utils;

import com.tunkbook.dogapp.constant.JwtClaimKeys;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.Optional;

public class AuthUtils {
    //私有方法，防止创建new authutls
    private AuthUtils() {
    }

    public static Optional<Long> getUserId(Authentication authentication) {
        if (authentication == null) {
            return Optional.empty();
        }

        Object details = authentication.getDetails();

        if (!(details instanceof Map<?, ?> claims)) {
            return Optional.empty();
        }

        Object idValue = claims.get(JwtClaimKeys.ID);
        if (!(idValue instanceof Number)) {
            return Optional.empty();
        }

        return Optional.of(((Number) idValue).longValue());
    }
}
