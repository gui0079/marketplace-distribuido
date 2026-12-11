package com.marketplace.backend.security;

import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RevokedTokenService {

    private final Map<String, Date> revokedTokens = new ConcurrentHashMap<>();

    public void revokeToken(String token, Date expirationDate) {
        removeExpiredTokens();
        revokedTokens.put(token, expirationDate);
    }

    public boolean isTokenRevoked(String token) {
        Date expirationDate = revokedTokens.get(token);
        if (expirationDate == null) {
            return false;
        }

        if (expirationDate.before(new Date())) {
            revokedTokens.remove(token);
            return false;
        }

        return true;
    }

    private void removeExpiredTokens() {
        Date now = new Date();
        revokedTokens.entrySet().removeIf(entry -> entry.getValue().before(now));
    }
}
