package com.tribe.onecolive.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import java.time.Instant;
import java.util.UUID;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.UUID;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  @Value("${security.jwt.secret-key}")
  private String secretKey;

  @Value("${security.jwt.expiration-time}")
  private long jwtExpiration;

  @Value("${security.jwt.refresh-expiration-time}")
  private long refreshExpiration;

  @Value("${security.jwt.issuer}")
  private String issuer;

  @Value("${security.jwt.audience}")
  private String audience;

  // Extract username from token
  public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  // Generate Access Token and Refresh Token pair
  public String generateTokenPair(UserDetails userDetails) {
    String accessToken = generateAccessToken(userDetails);
    String refreshToken = generateRefreshToken(userDetails);
    // In a real application, you might return these in a DTO/Map to be handled by the client.
    return "{\"accessToken\":\"" + accessToken + "\",\"refreshToken\":\"" + refreshToken + "\"}";
  }

  private String generateAccessToken(UserDetails userDetails) {
    return Jwts.builder()
        .setSubject(userDetails.getUsername())
        .issuedAt(Date.from(Instant.now()))
        .expiration(Date.from(Instant.now().plusSeconds(jwtExpiration)))
        .compact();
  }

  private String generateRefreshToken(UserDetails userDetails) {
    return Jwts.builder()
        .setSubject(userDetails.getUsername())
        .issuedAt(Date.from(Instant.now()))
        .expiration(Date.from(Instant.now().plusSeconds(refreshExpiration)))
        .compact();
  }

  // Extract a specific claim
  public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  // Generate Access Token
  public String generateToken(UserDetails userDetails) {
    return generateToken(new HashMap<>(), userDetails);
  }

  // Generate Access Token with extra claims
  public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
    return buildToken(extraClaims, userDetails, jwtExpiration);
  }

  // Generate Refresh Token
  public String generateRefreshToken(UserDetails userDetails) {
    return buildToken(new HashMap<>(), userDetails, refreshExpiration);
  }

  // Get access token expiration time
  public long getExpirationTime() {
    return jwtExpiration;
  }

  // Get refresh token expiration time
  public long getRefreshExpirationTime() {
    return refreshExpiration;
  }

  // Build a JWT token with claims, subject, and expiration time
  private String buildToken(
      Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
    return Jwts.builder()
        .setClaims(extraClaims)
        .setSubject(userDetails.getUsername())
        .setIssuer(issuer)
        .setAudience(audience)
        .setIssuedAt(new Date(System.currentTimeMillis()))
        .setExpiration(new Date(System.currentTimeMillis() + expiration))
        .signWith(getSignInKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  // Validate token against user details
  public boolean isTokenValid(String token, UserDetails userDetails) {
    final String username = extractUsername(token);
    return (username.equals(userDetails.getUsername()))
        && !isTokenExpired(token)
        && isTokenIssuerValid(token)
        && isTokenAudienceValid(token);
  }

  // Validate token issuer
  private boolean isTokenIssuerValid(String token) {
    try {
      String tokenIssuer = extractClaim(token, Claims::getIssuer);
      return issuer.equals(tokenIssuer);
    } catch (Exception e) {
      return false;
    }
  }

  // Validate token audience
  private boolean isTokenAudienceValid(String token) {
    try {
      String tokenAudience = extractClaim(token, Claims::getAudience);
      return audience.equals(tokenAudience);
    } catch (Exception e) {
      return false;
    }
  }

  // Check if token is expired
  public boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  // Extract expiration date from token
  private Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  // Extract all claims from the token
  private Claims extractAllClaims(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(getSignInKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
  }

  // Get the signing key for JWT token
  private Key getSignInKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
