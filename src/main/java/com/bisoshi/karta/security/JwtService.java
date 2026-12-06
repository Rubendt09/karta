package com.bisoshi.karta.security;

import com.bisoshi.karta.common.exception.InvalidTokenException;
import com.bisoshi.karta.modules.auth.model.User;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Set;

@ApplicationScoped
public class JwtService {

    public static final String CLAIM_TYPE = "type";
    public static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    @ConfigProperty(name = "jwt.secret")
    String secret;

    @ConfigProperty(name = "jwt.expiration")
    Long expiration;

    @ConfigProperty(name = "jwt.refresh-expiration")
    Long refreshExpiration;

    @Inject
    JWTParser jwtParser;

    public String generateToken(User user) {
        return buildToken(user, expiration, TYPE_ACCESS);
    }

    public String generateRefreshToken(User user) {
        return buildToken(user, refreshExpiration, TYPE_REFRESH);
    }

    public String extractRefreshSubject(String token) {
        try {
            JsonWebToken jwt = jwtParser.verify(token, secretKey(secret));
            if (!TYPE_REFRESH.equals(jwt.getClaim(CLAIM_TYPE))) {
                throw new InvalidTokenException("El token no es un refresh token");
            }
            return jwt.getSubject();
        } catch (ParseException e) {
            throw new InvalidTokenException(e.getMessage());
        }
    }

    private String buildToken(User user, long ttl, String type) {
        Instant now = Instant.now();
        return Jwt.subject(user.getEmail())
                .upn(user.getEmail())
                .groups(Set.of(user.getRole().name()))
                .claim(CLAIM_TYPE, type)
                .issuedAt(now)
                .expiresAt(now.plusMillis(ttl))
                .signWithSecret(secret);
    }

    static SecretKey secretKey(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
