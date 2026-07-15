package com.tunkbook.dogapp.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtils {
    private static Key signKey;
    @Getter
    private static long accessExpiration;
    @Getter
    private static long refreshExpiration;

    public JwtUtils(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-expiration-ms}") long accessExpiration,
            @Value("${jwt.refresh-expiration-ms}") long refreshExpiration
    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("AL MENOS 32 BITS JWT_SECRET ");
        }

        JwtUtils.signKey = Keys.hmacShaKeyFor(keyBytes);
        JwtUtils.accessExpiration = accessExpiration;
        JwtUtils.refreshExpiration = refreshExpiration;
    }


    // generar JWT
    public static String genJwt(Map<String, Object> claims, long ttlMs) {

        return Jwts.builder()
                .signWith(signKey, SignatureAlgorithm.HS256)// algorithm firma con clave
                .setClaims(claims)//establecer objeto que quiere
                .setExpiration(new Date(System.currentTimeMillis()+ttlMs)) // establecer tiempo de expiracion
                .compact();
    }

    // parsear JWT
    public  static Map<String, Object> parseJwt(String token) {

        // devolver map<key,value>
        return Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(token) // parsear el token
                .getBody();
    }

    //double jwt refresh y access，2个jwt时间不一样，分开设置
    public static String genAccessJwt(Map<String, Object> claims) {
        return genJwt(claims, accessExpiration);
    }

    public static String genRefreshJwt(Map<String, Object> claims) {
        return genJwt(claims, refreshExpiration);
    }
}
