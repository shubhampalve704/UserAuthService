package com.healthcare.userauthservice.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.userauthservice.model.PasswordResetToken;

public interface PasswordResetTokenRepo extends JpaRepository<PasswordResetToken, Long> {
		PasswordResetToken findByToken(String token);
		PasswordResetToken findByUserId(Integer userId);
}
