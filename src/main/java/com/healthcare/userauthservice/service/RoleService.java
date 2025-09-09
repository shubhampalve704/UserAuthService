package com.healthcare.userauthservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.healthcare.userauthservice.model.Role;
import com.healthcare.userauthservice.repo.RoleRepository;

@Service
public class RoleService {

	@Autowired
	private RoleRepository repo;
	
	public Role findByName(String name) {
		return repo.findByName(name).orElse(null);
	}
}
