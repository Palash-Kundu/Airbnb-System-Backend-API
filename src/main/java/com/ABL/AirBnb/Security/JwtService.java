package com.ABL.AirBnb.Security;

import com.ABL.AirBnb.Entity.Auth.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
@AllArgsConstructor
@NoArgsConstructor
public class JwtService {
    @Value("${jwt.secret_key}")
    private String secret_key;
    public SecretKey getJwtSecretKey(){
        return Keys.hmacShaKeyFor(secret_key.getBytes(StandardCharsets.UTF_8));
    }
    public String generateAccessToke(User user){
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role",user.getRoleSet())
                .claim("email",user.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+(1000*60*5)))
                .signWith(getJwtSecretKey())
                .compact();
    }
    public String generateRefreshToken(User user){
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+(1000L*60*60*60*2)))
                .signWith(getJwtSecretKey())
                .compact();
    }
    public Long getUserIdFromJwtToke(String jwtToken){
        Claims claims = Jwts.parser()
                .verifyWith(getJwtSecretKey())
                .build()
                .parseSignedClaims(jwtToken)
                .getPayload();
        return Long.valueOf(claims.getSubject());
    }



}
