
package com.example.gyakbeadando26.config;

import com.example.gyakbeadando26.entity.User;
import com.example.gyakbeadando26.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        createUser(
                "demo_user",
                "DemoUser2026!",
                "USER"
        );

        createUser(
                "demo_admin",
                "DemoAdmin2026!",
                "ADMIN"
        );

        System.out.println(
                "[DEMO] Oktatoi tesztfiokok letrehozva."
        );
    }

    private void createUser(
            String username,
            String password,
            String role) {

        boolean exists = userRepository.findAll()
                .stream()
                .anyMatch(user ->
                        username.equals(user.getUsername()));

        if (exists) {
            return;
        }

        User user = new User();

        user.setUsername(username);

        user.setPassword(
                passwordEncoder.encode(password)
        );

        user.setRole(role);

        userRepository.save(user);
    }
}
