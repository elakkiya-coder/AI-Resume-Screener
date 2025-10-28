package com.elakkiya.jobportal.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {
    private final String jwtsecret = "9d3c8e1f2a5b7c9e0a1d3f6b8c2e4a7f9d1b0c3e5f7a9d8b6c4e2f1a0d3b5c7e";
    private final long jwtExpirationMs = 86400000;

    private SecretKey getSigninKey(){
        return Keys.hmacShaKeyFor(jwtsecret.getBytes());
    }

    //Generate JWT
    public String generateToken(Long userId,String role) {
        SecretKey key = getSigninKey();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date((new Date().getTime()) + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    //Get UserId from token
    public Long getUserIdFromToken(String token){
        return Long.parseLong(Jwts
                .parser()
                .verifyWith(getSigninKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject());
    }

    //Get role from token
    public String getRoleFromToken(String token)
    {
        return (String)Jwts
                .parser()
                .verifyWith(getSigninKey())
                .build()
                .parseSignedClaims(token)
                .getBody()
                .get("role");
    }

    //Validate JWT
    public boolean validateToken(String token){
        try{
            Jwts
                    .parser()
                    .verifyWith(getSigninKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        }
        catch(JwtException e){
            e.printStackTrace();
        }
        return false;
    }
}
