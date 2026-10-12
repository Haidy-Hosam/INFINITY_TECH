package com.INFINITY_TECH.INFINITY_TECH.security;

import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.function.Function;

@Component
public class JwtHelper {
    @Value("${JWT_SECRET}")
    private String JWT_SECRET;
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration; // 900000

    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, User user) {
        try {
            Claims claims = extractAllClaims(token);

            String email = claims.getSubject();
            final Date tokenExpirationDate = claims.getExpiration();

            boolean emailMatch = Objects.equals(email, user.getUsername());
            boolean tokenNotExpired =
                    tokenExpirationDate != null && tokenExpirationDate.after(new Date());
            return emailMatch && tokenNotExpired;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

//-------------------------------------------------------------------------------------------------

///                                    Overloading
public String generateToken(UserDetails userDetails) {
    return this.generateToken(new HashMap<>(), userDetails);
}

public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
    long now = System.currentTimeMillis();

    return Jwts
            .builder()
            .claims(extraClaims)
            .subject(userDetails.getUsername())// Emmmmmmail Not UserName
            .issuedAt(new Date(now))
            .expiration(new Date(now + accessTokenExpiration))
            .signWith(getSignInKey())
            .compact();
}

public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
}

private Claims extractAllClaims(String token) {
    return Jwts
            .parser()
            .verifyWith(getSignInKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
}

private SecretKey getSignInKey() {
    byte[] keyBytes = Decoders.BASE64.decode(JWT_SECRET);
    return Keys.hmacShaKeyFor(keyBytes);
}

}