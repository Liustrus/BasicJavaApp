package com.example.predictionapp.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository
                    .findByName(RoleType.ROLE_ADMIN)
                    .orElseGet(() -> roleRepository.save(
                            Role.builder().name(RoleType.ROLE_ADMIN).build()));

            User admin = User.builder()
                    .username("admin")
                    .password(encoder.encode("admin"))
                    .fullName("Admin User")
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
        }
    }
}
