package com.travel.user.config;

import com.travel.user.entity.User;
import com.travel.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        userRepository.save(new User(null, "John Doe", "john@example.com", "+1234567890", true));
        userRepository.save(new User(null, "Jane Smith", "jane@example.com", "+0987654321", true));
        userRepository.save(new User(null, "Bob Wilson", "bob@example.com", "+1122334455", false));
    }
}
