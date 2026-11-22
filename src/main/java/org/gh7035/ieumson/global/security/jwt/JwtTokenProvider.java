package org.gh7035.ieumson.global.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.exception.TokenException;
import org.gh7035.ieumson.global.security.auth.CustomUserDetailsService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private final CustomUserDetailsService customUserDetailsService;

    private static final String CLAIM_TYPE = "type";
    private static final String ACCESS_TYPE = "access";
    private static final String REFRESH_TYPE = "refresh";

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(String loginId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(loginId)
                .claim(CLAIM_TYPE, ACCESS_TYPE)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + jwtProperties.getAccessTokenExpiry()))
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(String loginId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(loginId)
                .claim(CLAIM_TYPE, REFRESH_TYPE)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + jwtProperties.getRefreshTokenExpiry()))
                .signWith(getSigningKey())
                .compact();
    }

    public Authentication getAuthentication(String token) {
        Claims claims = getClaimsFromToken(token);
        String tokenType = claims.get(CLAIM_TYPE, String.class);
        if (!ACCESS_TYPE.equals(tokenType)) {
            throw new TokenException(GlobalErrorCode.INVALID_TOKEN);
        }
        String loginId = claims.getSubject();
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(loginId);
        if (!userDetails.isEnabled() || !userDetails.isAccountNonLocked()
                || !userDetails.isAccountNonExpired() || !userDetails.isCredentialsNonExpired()) {
            throw new TokenException(GlobalErrorCode.INVALID_TOKEN);
        }
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    public String resolveToken(HttpServletRequest request) {
        String headerValue = request.getHeader(jwtProperties.getHeader());
        String bearerPrefix = jwtProperties.getPrefix() + " ";
        if (headerValue != null && headerValue.startsWith(bearerPrefix)) {
            return headerValue.substring(bearerPrefix.length());
        }
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;

        return Arrays.stream(cookies)
                .filter(cookie -> "accessToken".equals(cookie.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .orElse(null);
    }

    public String getLoginIdFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    public String getLoginIdFromRefreshToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (!REFRESH_TYPE.equals(claims.get(CLAIM_TYPE, String.class))) {
            throw new TokenException(GlobalErrorCode.INVALID_TOKEN);
        }
        return claims.getSubject();
    }

    public boolean isValidateToken(String token) {
        try {
            getClaimsFromToken(token);
            return true;
        } catch (TokenException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new TokenException(GlobalErrorCode.TOKEN_EXPIRED, e);
        } catch (JwtException e) {
            throw new TokenException(GlobalErrorCode.INVALID_TOKEN, e);
        }
    }
}
