package com.bisoshi.karta.security;

import io.smallrye.jwt.algorithm.SignatureAlgorithm;
import io.smallrye.jwt.auth.principal.JWTAuthContextInfo;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Set;

/**
 * Verificacion HS256 con el secreto compartido jwt.secret (el mismo que usaba jjwt en la version Spring).
 * smallrye-jwt solo acepta claves en formato PEM/JWK por configuracion, por eso se produce el contexto aqui.
 */
@ApplicationScoped
public class JwtAuthContextProducer {

    @ConfigProperty(name = "jwt.secret")
    String secret;

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @Produces
    @Alternative
    @Priority(1)
    @ApplicationScoped
    JWTAuthContextInfo jwtAuthContextInfo() {
        JWTAuthContextInfo info = new JWTAuthContextInfo(JwtService.secretKey(secret), issuer);
        info.setSignatureAlgorithm(Set.of(SignatureAlgorithm.HS256));
        return info;
    }
}
