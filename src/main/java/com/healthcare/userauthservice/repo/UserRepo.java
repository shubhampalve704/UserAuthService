package com.healthcare.userauthservice.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.healthcare.userauthservice.model.Users;

@Repository
public interface UserRepo extends JpaRepository<Users, Integer> {

    Users findByUsername(String username);
    Users findByEmail(String email);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);
}
