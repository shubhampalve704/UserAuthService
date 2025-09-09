package com.healthcare.userauthservice.startup;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.healthcare.userauthservice.model.Permission;
import com.healthcare.userauthservice.model.Role;
import com.healthcare.userauthservice.repo.PermissionRepository;
import com.healthcare.userauthservice.repo.RoleRepository;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public void run(String... args) throws Exception {
        // Ensure permissions exist
        Permission readOwn = permissionRepository.findByName("read:own_records")
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .name("read:own_records")
                                .build()
                ));

        Permission writeOwn = permissionRepository.findByName("write:own_profile")
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .name("write:own_profile")
                                .build()
                ));

        Permission manageUsers = permissionRepository.findByName("manage:users")
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .name("manage:users")
                                .build()
                ));

        Permission managePatients = permissionRepository.findByName("manage:patients")
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .name("manage:patients")
                                .build()
                ));

        // Ensure roles exist and assign permissions
        roleRepository.findByName("PATIENT")
                .orElseGet(() -> {
                    Role role = Role.builder()
                            .name("PATIENT")
                            .permissions(Set.of(readOwn, writeOwn))
                            .build();
                    return roleRepository.save(role);
                });

        roleRepository.findByName("ADMIN")
                .orElseGet(() -> {
                    Role role = Role.builder()
                            .name("ADMIN")
                            .permissions(Set.of(manageUsers, managePatients, readOwn, writeOwn))
                            .build();
                    return roleRepository.save(role);
                });
    }
}








//package com.healthcare.userauthservice.startup;
//
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import com.healthcare.userauthservice.model.Permission;
//import com.healthcare.userauthservice.model.Role;
//import com.healthcare.userauthservice.repo.PermissionRepository;
//import com.healthcare.userauthservice.repo.RoleRepository;
//
//import java.util.Set;
//
//import org.springframework.beans.factory.annotation.Autowired;
//
//@Component
//public class DataInitializer implements CommandLineRunner {
//
//    @Autowired
//    private RoleRepository roleRepository;
//    @Autowired
//    private PermissionRepository permissionRepository;
//
//   @Override
//public void run(String... args) throws Exception {
//    // Permissions
//
//	  Permission readOwn= permissionRepository.findByName("read:own_records").isEmpty()?null:
//		  			  permissionRepository.findByName("read:own_records").get();
//	  
//	  Permission writeOwn= permissionRepository.findByName("write:own_profile").isEmpty()?null:
//		  			  permissionRepository.findByName("write:own_profile").get();
//
//    // Role
//    Role patientRole = roleRepository.findByName("PATIENT")
//            .orElseGet(() -> {
//                Role role = Role.builder()
//                        .name("PATIENT")
//                        .permissions(Set.of(readOwn, writeOwn))
//                        .build();
//                return roleRepository.save(role);
//            });
//}
//
//}
