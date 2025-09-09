package com.healthcare.userauthservice.service;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.healthcare.userauthservice.model.PasswordDto;
import com.healthcare.userauthservice.model.PasswordResetToken;
import com.healthcare.userauthservice.model.RefreshToken;
import com.healthcare.userauthservice.model.Role;
import com.healthcare.userauthservice.model.UserRegistrationRequest;
import com.healthcare.userauthservice.model.Users;
import com.healthcare.userauthservice.repo.PasswordResetTokenRepo;
import com.healthcare.userauthservice.repo.UserRepo;

import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.mail.SimpleMailMessage;


@Service
public class UserService {

    @Autowired
    private UserRepo repo;
    @Autowired
    private AuthenticationManager authManager;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private PasswordResetTokenRepo passwordTokenRepository;
    @Autowired
    private JavaMailSender mailSender;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    public Users register(@RequestBody UserRegistrationRequest userRequest) {
    	if(userRequest.getAcceptTerms() == null || !userRequest.getAcceptTerms()) {
    		throw new IllegalArgumentException("Terms must be accepted");
		}
//    	System.out.println("Printing User eq"+userRequest);
//    	if(userRequest.getPassword()!= userRequest.getConfirmPassword()) {
//    		throw new IllegalArgumentException("Passwords do not match");
//    	}
    	Role patientRole = roleService.findByName("PATIENT");
		Users user = Users.builder()
				.email(userRequest.getEmail())
				.username(userRequest.getEmail())
				.firstName(userRequest.getProfile().getFirstName())
				.lastName(userRequest.getProfile().getLastName())
				.phone(userRequest.getProfile().getPhone())
				.dateOfBirth(userRequest.getProfile().getDateOfBirth())
				.acceptTerms(userRequest.getAcceptTerms())
				.verificationMethod(userRequest.getVerificationMethod())
				.roles(Set.of(patientRole))
				.build();
		
		if(repo.existsByUsername(user.getUsername())) {
			throw new IllegalArgumentException("Username already exists");
		}
		if(repo.existsByEmail(user.getEmail())) {
			throw new IllegalArgumentException("Email already exists");
    	}
    	
        user.setPassword(encoder.encode(userRequest.getPassword()));
        repo.save(user);
        return user;
    }
	public ResponseEntity<?> verify(String username, String password) {
		// TODO Auto-generated method stub
		org.springframework.security.core.Authentication authentication =
				 authManager.authenticate
		(new UsernamePasswordAuthenticationToken(username, password));
	 		if(authentication.isAuthenticated()) {
	 			Users user = repo.findByUsername(username);
	 			String accessToken= jwtService.generateAccessToken(user);
		 		RefreshToken refreshToken = jwtService.createRefreshToken(user);
		 		Map<String, Object> response = new HashMap<>();
		 	    response.put("accessToken", accessToken);
		 	    response.put("refreshToken", refreshToken.getToken());
		 	    response.put("tokenType", "Bearer");
		 	    response.put("expiresIn", 900); // 15 min in seconds
		 	    response.put("user", user); // include roles and permissions as needed

		 	    return ResponseEntity.ok(response);
	 		}
			
			return ResponseEntity.badRequest().body("Invalid Credentials");
	}
	public ResponseEntity<?> resetPassword(HttpServletRequest request,String email) {
		
//		String email= request.get("email");
    	if(email==null || email.isEmpty()) {
    		return ResponseEntity.badRequest().body("Email is Required");
    	}
    	Users  user=repo.findByEmail(email);
    	if(user==null) {
    		return ResponseEntity.badRequest().body("No user found with this email");
    		
    	}
        String token = UUID.randomUUID().toString();
        this.createPasswordResetTokenForUser(user, token);
        mailSender.send(constructResetTokenEmail(getAppUrl(request), 
        	      request.getLocale(), token, user));


    	return ResponseEntity.ok("Password reset link sent to your email :"+email);
	}
	private String getAppUrl(HttpServletRequest request) {
	    return request.getScheme() + "://" +      // http or https
	           request.getServerName() +          // localhost or domain
	           ":" + request.getServerPort() +    // 8080, 80, etc.
	           request.getContextPath();          // app name if any
	}

	public void createPasswordResetTokenForUser(Users user, String token) {
	    PasswordResetToken myToken=new PasswordResetToken();
	    myToken.setToken(token);
	    myToken.setUser(user);
	    myToken.setExpiryDate(LocalDateTime.now().plusMinutes(60*24)); // 24 hours
	    passwordTokenRepository.save(myToken);
	}
	private SimpleMailMessage constructResetTokenEmail(
			  String contextPath, Locale locale, String token, Users user) {
			    String url = contextPath + "/api/v1/auth/user/changePassword?token=" + token;
			    String message = "Hello " + user.getFirstName() + ",\n\n" +
		                 "We received a request to reset your password. " +
		                 "Click the link below to set a new password:";

			    return constructEmail("Reset Password", message + " \r\n" + url, user);
			}

			private SimpleMailMessage constructEmail(String subject, String body, 
			  Users user) {
			    SimpleMailMessage email = new SimpleMailMessage();
			    email.setSubject(subject);
			    email.setText(body);
			    email.setTo(user.getEmail());
			    email.setFrom("arogyaconnect11@gmail.com");
			    return email;
			}
			public String showChangePasswordPage(Locale locale, Model model, String token) {
				String result = validatePasswordResetToken(token);
				System.out.println("Result "+result);
		        if(result != null) {
		            String message ="Invalid Token";
		            return "redirect:/login.html?lang=" 
		                + locale.getLanguage() + "&message=" + message;
		        } else {
		        	
		            model.addAttribute("token", token);
		            return "redirect:/updatePassword.html?lang=" + locale.getLanguage();
		        }
			}
			public String validatePasswordResetToken(String token) {
			    final PasswordResetToken passToken = passwordTokenRepository.findByToken(token);

			    return !isTokenFound(passToken) ? "invalidToken"
			            : isTokenExpired(passToken) ? "expired"
			            : null;
			}

			private boolean isTokenFound(PasswordResetToken passToken) {
			    return passToken != null;
			}

			private boolean isTokenExpired(PasswordResetToken passToken) {
				System.out.println("Expiry Date "+passToken.getExpiryDate());
			    if (passToken == null || passToken.getExpiryDate() == null) {
			        // Treat missing token or expiry as expired
			        return true;
			    }
			    return passToken.getExpiryDate().isBefore(LocalDateTime.now());
			}
			public ResponseEntity<String> savePassword(@Valid @RequestBody PasswordDto passwordDto) {

			    // Validate the token
			    String result = validatePasswordResetToken(passwordDto.getToken());

			    if (result != null) {
			        // Token is invalid or expired
			        String message = result.equals("invalidToken") ? 
			                         "Invalid password reset token." : 
			                         "Password reset token has expired.";
			        return ResponseEntity.badRequest().body(message);
			    }

			    // Fetch user by token
			    Optional<Users> userOpt = getUserByPasswordResetToken(passwordDto.getToken());
			    if (userOpt.isPresent()) {
			        changeUserPassword(userOpt.get(), passwordDto.getNewPassword());
			        return ResponseEntity.ok("Password has been reset successfully.");
			    } else {
			        return ResponseEntity.badRequest().body("User not found for the provided token.");
			    }
			}
			public void changeUserPassword(Users user, String password) {
			    user.setPassword(encoder.encode(password));
			    repo.save(user);
			}
			Optional<Users> getUserByPasswordResetToken(String token) {
			    PasswordResetToken passToken = passwordTokenRepository.findByToken(token);
			    if (passToken != null) {
			        return Optional.of(passToken.getUser());
			    }
			    return Optional.empty();
			}
			public Users getByUsername(String username) {
				// TODO Auto-generated method stub
				Users user= repo.findByUsername(username);
				if(user!=null)
					return user;
				
				return null;
			}


}
