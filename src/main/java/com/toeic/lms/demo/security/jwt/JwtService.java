package com.toeic.lms.demo.security.jwt;

/*
generate token
get user information from token
verify token is expired or not => need a secret key and expired time
 */

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service

public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration}")
    private Long expirationTime;

    // generate token
    public String generateToken(UserDetails userDetails) {
        // claims in JWT = key-value pairs on payload, used for deliver information about user and additional metadata
        Map<String, Object> claims = new HashMap<>();
        // you can add role: claims.put("roles", userDetails.getAuthorities().stream().findFirst().get().getAuthority());

        // add authority to claims
        claims.put("authorities", userDetails.getAuthorities());
        // add roles
        claims.put("roles", userDetails.getAuthorities().stream().findFirst().get().getAuthority());



        // used for create token
        return createToken(claims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        // implementation to create JWT token using claims, subject, secretKey and expirationTime
        return Jwts.builder()
                .setClaims(claims)
                // set subject helps to identify who sends the request
                .setSubject(subject)
                // started time
                .setIssuedAt(new java.util.Date(System.currentTimeMillis()))
                // expired time
                .setExpiration(new java.util.Date(System.currentTimeMillis() + expirationTime))
                // signature with secret key
                // HS256 is the standard algorithm for its popularity and convenience
                // HS512 is more secure than HS256 but slower and runs on 64-bit architecture
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // convert secretKey string to Key object
    private Key getSigningKey() {
        // implementation to get signing key from secretKey
        byte [] keyBytes = java.util.Base64.getDecoder().decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // get username to token
    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    // get claims from token
    // must input claims to extract information from token
    public <T> T extractClaims(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // use to extract claims from token
    private Claims extractAllClaims (String token) {
        return Jwts.parserBuilder()
                // get signing key to verify token
                .setSigningKey(getSigningKey())
                .build()
                // parse token to get claims
                /*

                + parseClaimsJws(token) is used to parse the JWT token and verify its signature
                jws = json web signature
                + valid signature of token
                + if the signature is valid, it returns a Jws<Claims> object that contains the claims in the token
                => used for when you need to validate token and not fake shit

                + parseClaimsJwt(token) is used to parse the JWT token without verifying its signature
                + only extract header and payload from token, skip signature
                + allow to read token even if the signature is invalid or missing
                => don't use for authorization because someone can easily change payload without being detected

                 */
                .parseClaimsJws(token)
                // get body of claims
                .getBody();
    }

    // validate token => need a secret key and expired time
    // when in production, need to convert form user info of database into user details
    public Boolean validateToken (String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // token is valid if username is correct and token is not expired
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // verify token is expired or not
    private Boolean isTokenExpired(String token) {
        Date expiration = extractClaims(token, Claims::getExpiration);
        // compare if expiration date is before current date => expired
        // if not expired => return false
        return expiration.before(new Date());
    }


    public UserDetails getUserDetailsFromToken(String token) {
        String username = extractUsername(token);
        // create a UserDetails object with the extracted username
        return new org.springframework.security.core.userdetails.User(username, "", new java.util.ArrayList<>());
    }

}
