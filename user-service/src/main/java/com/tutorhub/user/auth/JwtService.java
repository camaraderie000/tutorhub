package com.tutorhub.user.auth;

import com.nimbusds.jose.jwk.RSAKey;
import com.tutorhub.user.config.JwtProperties;
import com.tutorhub.user.user.User;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final RSAKey rsaKey;
    private final JwtProperties properties;

    public JwtService(JwtEncoder encoder, RSAKey rsaKey, JwtProperties properties) {
        this.encoder = encoder;
        this.rsaKey = rsaKey;
        this.properties = properties;
    }

    public String createAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(properties.accessTtl()))
                .claim("roles", List.of(user.getRole().name()))
                .claim("name", user.getDisplayName())
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(rsaKey.getKeyID()).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}