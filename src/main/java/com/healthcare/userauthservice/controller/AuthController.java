package com.healthcare.userauthservice.controller;

import com.healthcare.userauthservice.model.LoginRequest;
import com.healthcare.userauthservice.model.PasswordDto;
import com.healthcare.userauthservice.model.RefreshToken;
import com.healthcare.userauthservice.model.UserRegistrationRequest;
import com.healthcare.userauthservice.model.Users;
import com.healthcare.userauthservice.repo.RefreshTokenRepository;
import com.healthcare.userauthservice.service.JwtService;
import com.healthcare.userauthservice.service.UserService;

import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private UserService service;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    

    @GetMapping("/me")
    public Users getCurrentUser(HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);
			String username = jwtService.extractUsername(token);
			return service.getByUsername(username);
		}
		return null;
	}
    
    @PostMapping("/register")
    public Users register(@RequestBody UserRegistrationRequest userRequest) {
        return service.register(userRequest);

    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    	return service.verify(request.getUsername(),request.getPassword());
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAccessToken(@RequestBody Map<String, String> request) {
        String requestRefreshToken = request.get("refreshToken");
        if (requestRefreshToken == null || requestRefreshToken.isEmpty()) {
            return ResponseEntity.badRequest().body("Refresh token is required");
        }

        Optional<RefreshToken> optionalToken = refreshTokenRepository.findByToken(requestRefreshToken);
        if (optionalToken.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid refresh token");
        }

        RefreshToken refreshToken = optionalToken.get();
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            return ResponseEntity.status(401).body("Refresh token expired. Please login again.");
        }

        Users user = refreshToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user);

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", newAccessToken);
        response.put("refreshToken", requestRefreshToken);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", 900);

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {
		String requestRefreshToken = request.get("refreshToken");
		if (requestRefreshToken == null || requestRefreshToken.isEmpty()) {
			return ResponseEntity.badRequest().body("Refresh token is required");
		}

		Optional<RefreshToken> optionalToken = refreshTokenRepository.findByToken(requestRefreshToken);
		if (optionalToken.isPresent()) {
			refreshTokenRepository.delete(optionalToken.get());
		}

		return ResponseEntity.ok("Logged out successfully");
    }
    
    
    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(HttpServletRequest request,@RequestParam("email") String email){
    	return service.resetPassword(request,email);
    	}
    
    @GetMapping("/user/changePassword")
    public String showChangePasswordPage(Locale locale, Model model, 
      @RequestParam("token") String token) {
        return service.showChangePasswordPage(locale, model, token);
    }
    
    @PostMapping("/user/savePassword")
    public ResponseEntity<String> savePassword(@Valid @RequestBody PasswordDto passwordDto) {
    
    			return service.savePassword(passwordDto);
    }
    



}
