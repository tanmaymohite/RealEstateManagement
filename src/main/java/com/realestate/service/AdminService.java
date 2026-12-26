
package com.realestate.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.realestate.entity.Admin;
import com.realestate.repository.AdminRepository;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Admin createAdmin(String username, String password) {

        if (adminRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Admin username already exists");
        }

        if (adminRepository.count() >= 1) {
            throw new IllegalStateException(
                    "Only one administrator is allowed");
        }

        Admin admin = new Admin();

        admin.setUsername(username);
        admin.setPasswordHash(
                passwordEncoder.encode(password));

        admin.setEnabled(true);

        return adminRepository.save(admin);
    }
}
