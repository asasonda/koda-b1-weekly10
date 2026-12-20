package com.koda.kodaweekly9.auth.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.koda.kodaweekly9.auth.exception.RoleNotFoundException;
import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.models.UserRole;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.auth.repository.RoleRepository;
import com.koda.kodaweekly9.auth.repository.UserRoleRespository;

@Configuration(proxyBeanMethods = false)
public class AdminSeeder {

    @Bean
    CommandLineRunner seedAdmin(
        AppUserRepository users,
        RoleRepository roles,
        UserRoleRespository userRoles,
        PasswordEncoder passwordEncoder
    ){
        return args -> {
            if(users.existsByEmail("admin@kodadesk.com")){
                return ;
            }

            var adminRole = roles.findByName("ADMIN")
                    .orElseThrow(() -> new RoleNotFoundException("Role Admin belum tersedia di database"));

            var admin = new AppUser(
                "admin", 
                "A-000001", 
                "Administrator", 
                "admin@kodadesk.com", 
                "081334567890", 
                passwordEncoder.encode("Admin@12345")
            );

            admin = users.saveAndFlush(admin);
            var userRole = new UserRole(admin, adminRole);
            userRoles.save(userRole);
            admin.getUserRoles().add(userRole);
        };
    }
}
