package org.example.ss20_4.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.example.ss20_4.entity.Student;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtService {

    @Value("${security.jwt.secret}")
    private String secret;

    @Value("${security.jwt.issuer}")
    private String issuer;

    @Value("${security.jwt.access-token-minutes}")
    private long accessTokenMinutes;

    @Value("${security.jwt.refresh-token-days}")
    private long refreshTokenDays;

    public String generateAccessToken(Student student, Long tokenId) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(student.getEmail())
                .withClaim("studentId", student.getId())
                .withClaim("tokenId", tokenId)
                .withClaim("tokenType", "ACCESS")
                .withIssuedAt(now)
                .withExpiresAt(now.plus(accessTokenMinutes, ChronoUnit.MINUTES))
                .sign(algorithm());
    }

    public String generateRefreshToken(Student student) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(student.getEmail())
                .withClaim("studentId", student.getId())
                .withClaim("tokenType", "REFRESH")
                .withIssuedAt(now)
                .withExpiresAt(now.plus(refreshTokenDays, ChronoUnit.DAYS))
                .sign(algorithm());
    }

    public DecodedJWT verify(String token) {
        return JWT.require(algorithm())
                .withIssuer(issuer)
                .build()
                .verify(token);
    }

    public boolean isAccessToken(DecodedJWT decodedJWT) {
        return "ACCESS".equals(decodedJWT.getClaim("tokenType").asString());
    }

    public boolean isRefreshToken(DecodedJWT decodedJWT) {
        return "REFRESH".equals(decodedJWT.getClaim("tokenType").asString());
    }

    public Long getStudentId(DecodedJWT decodedJWT) {
        return decodedJWT.getClaim("studentId").asLong();
    }

    public Long getTokenId(DecodedJWT decodedJWT) {
        return decodedJWT.getClaim("tokenId").asLong();
    }

    public long getAccessTokenSeconds() {
        return accessTokenMinutes * 60;
    }

    private Algorithm algorithm() {
        return Algorithm.HMAC256(secret);
    }
}
