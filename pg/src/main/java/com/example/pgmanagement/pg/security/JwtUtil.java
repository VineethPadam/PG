package com.example.pgmanagement.pg.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

/**
 * Utility class for JWT operations.
 *
 * Responsibilities:
 * - Generate a signed JWT token after successful authentication
 * - Extract claims (username, role, expiration) from a token
 * - Validate a token (signature integrity + expiration check)
 *
 * Uses HMAC-SHA256 for signing. The secret key and expiration duration
 * are externalized in application.properties.
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expirationMs;

    /**
     * Constructor — reads JWT config from application.properties.
     * Converts the string secret into a cryptographic SecretKey.
     */
    public JwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // ───────────────────────── Token Generation ─────────────────────────

    /**
     * Generates a JWT token for an authenticated user.
     *
     * @param username the authenticated username (becomes the "subject")
     * @param role     the user's role (stored as a custom claim)
     * @return a signed JWT token string
     */
    public String generateToken(String username, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    // ───────────────────────── Claim Extraction ─────────────────────────

    /**
     * Extracts the username (subject) from the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the role from the token's custom claims.
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Extracts the expiration date from the token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic claim extractor — applies a resolver function to the parsed claims.
     *
     * @param token          the JWT token string
     * @param claimsResolver a function that extracts a specific claim
     * @param <T>            the return type of the claim
     * @return the extracted claim value
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses and returns all claims from the token.
     * Throws JwtException if the token is invalid or tampered with.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ───────────────────────── Token Validation ─────────────────────────

    /**
     * Validates a JWT token by checking:
     * 1. The signature is valid (not tampered)
     * 2. The token has not expired
     * 3. The username in the token matches the expected username
     *
     * @param token    the JWT token to validate
     * @param username the expected username to match against
     * @return true if the token is valid
     */
    public boolean validateToken(String token, String username) {
        try {
            String tokenUsername = extractUsername(token);
            return tokenUsername.equals(username) && !isTokenExpired(token);
        } catch (ExpiredJwtException e) {
            return false;
        } catch (JwtException e) {
            return false;
        }
    }

    /**
     * Checks if the token has expired.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
