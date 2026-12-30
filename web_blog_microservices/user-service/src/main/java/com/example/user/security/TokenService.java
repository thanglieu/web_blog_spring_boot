package com.example.user.security;

import com.example.user.api.CurrentUser;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

// [MỚI] Modular lưu CurrentUser vào HttpSession. Nay đăng nhập trả về JWT để các service độc lập tự kiểm tra.
/** Ký JWT HS256 cho người dùng vừa đăng nhập. Các service khác kiểm tra bằng cùng khóa. */
@Component
public class TokenService {
    private final JwtEncoder encoder;
    private final long ttlSeconds;

    public TokenService(@Value("${app.jwt.secret}") String secret,
                        @Value("${app.jwt.ttl-seconds}") long ttlSeconds) {
        SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.ttlSeconds = ttlSeconds;
    }

    public String issue(CurrentUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.valueOf(user.id()))
                .claim("username", user.username())
                .claim("name", user.name())
                .claim("role", user.role().name())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
