package com.tunkbook.dogapp.filters;

import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.constant.RedisConstants;
import com.tunkbook.dogapp.utils.JwtUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        // Public endpoints do not need an access token; refresh validates its refresh token in the controller
        return "/health".equals(path)
                || "/auth/email-code/request".equals(path)
                || "/auth/email-code/verify".equals(path)
                || "/auth/google/verify".equals(path)
                || "/auth/refresh".equals(path);
    }
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        Map<String, Object> claims;

        try {
            claims = JwtUtils.parseJwt(token);
        } catch (ExpiredJwtException e) {
            writeUnauthorized(response, "Access token expired");
            return;
        } catch (JwtException | IllegalArgumentException e) {
            writeUnauthorized(response, "Invalid access token");
            return;
        }

        String tokenType = (String) claims.get(JwtClaimKeys.TOKEN_TYPE);
        if (!JwtClaimKeys.ACCESS.equals(tokenType)) {
            writeUnauthorized(response, "Invalid access token");
            return;
        }

        String sid = (String) claims.get(JwtClaimKeys.SID);
        if (sid == null || sid.isBlank()) {
            writeUnauthorized(response, "Invalid access token");
            return;
        }

        Boolean exists = stringRedisTemplate.hasKey(RedisConstants.AUTH_SESSION_KEY + sid);
        if (!Boolean.TRUE.equals(exists)) {
            writeUnauthorized(response, "Session expired");
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        claims.get(JwtClaimKeys.EMAIL),
                        null,
                        List.of()
                );

        // Store JWT claims in details so controllers/services can read id, sid, and other claims
        authentication.setDetails(claims);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":0,\"msg\":\"" + message + "\"}");
    }
}

