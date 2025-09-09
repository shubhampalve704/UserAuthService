package com.healthcare.userauthservice.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.healthcare.userauthservice.model.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
		java.util.Optional<Role> findByName(String name);
}
