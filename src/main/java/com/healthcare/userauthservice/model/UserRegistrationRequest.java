package com.healthcare.userauthservice.model;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationRequest {

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Confirm Password is required")
    private String confirmPassword;

    @NotNull(message = "Profile details are required")
    private Profile profile;

    @NotNull(message = "You must accept the terms")
    private Boolean acceptTerms;

    @NotBlank(message = "Verification method is required")
    private String verificationMethod;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Profile {
        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @Pattern(regexp = "^[0-9\\-+]{9,15}$", message = "Invalid phone number")
        private String phone;

        @NotBlank(message = "Date of birth is required")
        private LocalDate dateOfBirth;  // Can switch to LocalDate if needed
    }
}
