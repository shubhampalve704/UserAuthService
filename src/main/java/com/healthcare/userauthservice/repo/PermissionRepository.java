package com.healthcare.userauthservice.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.userauthservice.model.Permission;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

	Optional<Permission> findByName(String string);

}
