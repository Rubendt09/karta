package com.bisoshi.karta.security;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * Solo los access tokens autentican peticiones; un refresh token enviado como Bearer se rechaza
 * (equivalente a la comprobacion de tipo que hacia JwtAuthenticationFilter en Spring).
 */
@ApplicationScoped
public class AccessTokenAugmentor implements SecurityIdentityAugmentor {

    @Override
    public Uni<SecurityIdentity> augment(SecurityIdentity identity, AuthenticationRequestContext context) {
        if (identity.getPrincipal() instanceof JsonWebToken jwt
                && !JwtService.TYPE_ACCESS.equals(jwt.getClaim(JwtService.CLAIM_TYPE))) {
            return Uni.createFrom().failure(new AuthenticationFailedException("El token no es un access token"));
        }
        return Uni.createFrom().item(identity);
    }
}
