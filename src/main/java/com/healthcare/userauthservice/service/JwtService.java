package com.healthcare.userauthservice.service;

//import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
//import java.util.Base64.Decoder;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

//import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import com.healthcare.userauthservice.model.RefreshToken;
import com.healthcare.userauthservice.model.Users;
import com.healthcare.userauthservice.repo.RefreshTokenRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class JwtService {
	
	@Autowired
	RefreshTokenRepository refreshTokenRepository;
	private String secretKey="";
	
//	constructor to generate key
	public JwtService() throws NoSuchAlgorithmException {
//		KeyGenerator keyGen =KeyGenerator.getInstance("HmacSHA256");
//		SecretKey sk = keyGen.generateKey();
//        
//		secretKey=java.util.Base64.getEncoder().encodeToString(sk.getEncoded());
		
		 // Generate secret key each time server restarts
        SecretKey sk = Jwts.SIG.HS256.key().build();
        secretKey = java.util.Base64.getEncoder().encodeToString(sk.getEncoded());
	}
	
	
	//method to generate refresh token
//	public RefreshToken createRefreshToken(Users user) {
//		
//	    RefreshToken refreshToken = RefreshToken.builder()
//	            .user(user)
//	            .token(UUID.randomUUID().toString())
//	            .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS)) // long-lived
//	            .build();
//	    // Remove existing refresh tokens for the user
//	    refreshTokenRepository.deleteByUser(user);
//	    return refreshTokenRepository.save(refreshToken);
//	}
	public RefreshToken createRefreshToken(Users user) {
	    RefreshToken refreshToken = refreshTokenRepository.findByUser(user)
	        .orElse(RefreshToken.builder().user(user).build());

	    refreshToken.setToken(UUID.randomUUID().toString());
	    refreshToken.setExpiryDate(Instant.now().plus(7, ChronoUnit.DAYS));

	    return refreshTokenRepository.save(refreshToken);
	}

	    

	
	// method to generate access token
	public String generateAccessToken(Users user) {
		Map<String, Object> claims= new HashMap<>();
		
		claims.put("role", user.getRoles());
		return Jwts.builder()
				.claims()
				.add(claims)
				.subject(user.getUsername())
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis()+1000*60*30))
				.and()
				.signWith(getKey())
				.compact();
				
		
	}

//	private Key getKey() {
//		// TODO Auto-generated method stub
//		byte[] keyBytes=Decoders.BASE64.decode(secretKey);
//		return Keys.hmacShaKeyFor(keyBytes);
//		
//	}
	private SecretKey getKey() {
	    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
	    return Keys.hmacShaKeyFor(keyBytes); // this already returns a SecretKey
	}



	public String extractUsername(String token) {
	    return Jwts.parser()
	            .verifyWith(getKey())   // use the same secret key for validation
	            .build()
	            .parseSignedClaims(token)
	            .getPayload()
	            .getSubject();  // subject = username
	}

	public boolean validateToken(String token, UserDetails userDetails) {
	    final String username = extractUsername(token);
	    return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
	}

	// helper method
	private boolean isTokenExpired(String token) {
	    Date expiration = Jwts.parser()
	            .verifyWith(getKey())
	            .build()
	            .parseSignedClaims(token)
	            .getPayload()
	            .getExpiration();
	    return expiration.before(new Date());
	}

}
