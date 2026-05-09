package com.banking.main.util;

import java.security.Key;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import com.banking.main.constants.SecurityConstants;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

    private final Key key = new SecretKeySpec(
            SecurityConstants.SECRET.getBytes(),
            SignatureAlgorithm.HS256.getJcaName()
    );

    // EXTRACT CLAIMS
    public Claims extractClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // VALIDATE TOKEN
    public boolean validateToken(String token) {

        try {

            Claims claims = extractClaims(token);

            System.out.println("JWT Claims: " + claims);

            return true;

        } catch (Exception e) {

            System.out.println("JWT ERROR: " + e.getMessage());

            return false;
        }
    }

    // EXTRACT EMAIL
    public String extractEmail(String token) {

        return extractClaims(token)
                .getSubject();
    }

    // EXTRACT ROLE
    public String extractRole(String token) {

        return extractClaims(token)
                .get("role", String.class);
    }
}