package com.exercise.project.security.jwt;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.exercise.project.common.util.JwtKeyPairUtil;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.security.AuthUserDetails;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class JwtTokenProviderImpl implements JwtTokenProvider {

    private String BEARER_PREFIX;
    private Integer JWT_TOKEN_EXPIRATION;
    private String ISSUER;

    private static final String CLAIM_USER_ID = "id";
    private static final String CLAIM_ROLES = "roles";

    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public JwtTokenProviderImpl(
        @Value("${project.jwt.bearer.prefix}")
        String bearerPrefix,
        @Value("${project.jwt.token.expiration}")
        Integer jwtTokenExpiration,
        @Value("${spring.application.name}")
        String issuer
    ) {
        BEARER_PREFIX = bearerPrefix;
        JWT_TOKEN_EXPIRATION = jwtTokenExpiration;
        ISSUER = issuer;
        this.privateKey = JwtKeyPairUtil.getPrivateKey();
        this.publicKey = JwtKeyPairUtil.getPublicKey();
    }

    @Override
    public Optional<String> parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith(BEARER_PREFIX)) {
            String token = headerAuth.substring(BEARER_PREFIX.length()).trim();
            return StringUtils.hasText(token) ? Optional.of(token) : Optional.empty();
        }
        return Optional.empty();
    }

    @SuppressWarnings("null")
    @Override
    public String generateAccessToken(User user) {
        List<String> roleNames = user.getRoles().stream()
                .map(RoleUser::name)
                .toList();

        Map<String, Object> claims = Map.of(
                CLAIM_USER_ID, user.getId().toString(),
                CLAIM_ROLES, roleNames
        );

        return buildToken(claims, user.getEmail(), JWT_TOKEN_EXPIRATION);
    }

    private String buildToken(
        Map<String, Object> extraClaims,
        String subject,
        long expirationMs
    ) {
        Instant now = Instant.now();

        JwtBuilder builder = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(privateKey);

        if (extraClaims != null && !extraClaims.isEmpty()) {
            builder.claims(extraClaims);
        }

        return builder.compact();
    }

    @Override
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    @Override
    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);

            return true;
        } catch (
            ExpiredJwtException
            | UnsupportedJwtException
            | MalformedJwtException
            | SecurityException
            | IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public AuthUserDetails buildUserDetailsFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        UUID id = UUID.fromString(
            claims.get("id", String.class)
        );
        List<String> roles = claims.get("roles", List.class);

        return new AuthUserDetails(
            id,
            getUsernameFromToken(token),
            claims.get("password", String.class),
            roles.stream().map(
                (role) -> RoleUser.valueOf(role)).collect(Collectors.toSet()
            )
        );
    }

    private Claims getClaimsFromToken(String token) {
        return Jwts.parser()
            .verifyWith(publicKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

}
