package com.auth.service.main.service;

import java.security.Key;
import java.util.Date;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

import com.auth.service.main.entity.AuthUser;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Service
public class JwtService {

    private static final String SECRET =
            "mysecretkeymysecretkeymysecretkey12345";

    private final Key key = new SecretKeySpec(
            SECRET.getBytes(),
            SignatureAlgorithm.HS256.getJcaName()
    );

//    public String generateToken(String email) {
//
//        return Jwts.builder()
//                .setSubject(email)
//                .setIssuedAt(new Date())
//                .setExpiration(
//                        new Date(System.currentTimeMillis() + 1000 * 60 * 60)
//                )
//                .signWith(key)
//                .compact();
//    }
    
    
    public String generateToken(AuthUser user) {

        return Jwts.builder()

                .setSubject(user.getEmail())

                .claim("role", user.getRole())

                .setIssuedAt(new Date())

                .setExpiration(
                        new Date(System.currentTimeMillis() + 1000 * 60 * 60)
                )

                .signWith(key)

                .compact();
    }

    public String extractEmail(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}