
package com.realestate.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.realestate.repository.AdminRepository;
import com.realestate.service.AdminService;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner initializeAdmin(
            AdminRepository adminRepository,
            AdminService adminService) {

        return args -> {

            if (adminRepository.count() == 0) {

                adminService.createAdmin(
                    "admin",
                    "Admin@12345"
                );

                System.out.println(
                    "Initial administrator created successfully."
                );

            } else {

                System.out.println(
                    "Administrator already exists. Skipping initialization."
                );
            }
        };
    }
}
