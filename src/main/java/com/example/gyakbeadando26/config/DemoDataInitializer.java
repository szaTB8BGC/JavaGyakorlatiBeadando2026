
package com.example.gyakbeadando26.config;

import com.example.gyakbeadando26.entity.User;
import com.example.gyakbeadando26.entity.Message;
import com.example.gyakbeadando26.repository.UserRepository;
import com.example.gyakbeadando26.repository.MessageRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Profile("demo & !rivendell & !local")
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            UserRepository userRepository,
            MessageRepository messageRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Tesztfelhasználók létrehozása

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

        // Tesztüzenetek létrehozása

        createDemoMessages();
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

    private void createDemoMessages() {

        if (messageRepository.count() > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        createMessage(
                "Teszt Elek",
                "teszt.elek@example.com",
                "Gratuláció a weboldalhoz",
                "Nagyon tetszik a Forma–1-es adatbázis. "
                        + "A weboldal áttekinthető és könnyen használható.",
                now.minusDays(5)
        );

        createMessage(
                "Minta Anna",
                "minta.anna@example.com",
                "Adatbázissal kapcsolatos kérdés",
                "Szeretném megtudni, hogy mely évekből "
                        + "érhetők el a versenyeredmények.",
                now.minusDays(3)
        );

        createMessage(
                "Demo Péter",
                "demo.peter@example.com",
                "Diagramok",
                "Különösen tetszenek az interaktív diagramok "
                        + "és a pilóták nemzetiségi statisztikái.",
                now.minusDays(2)
        );

        createMessage(
                "Minta Dániel",
                "minta.daniel@example.com",
                "REST API tesztelése",
                "Kipróbáltam a REST API lekérdezési végpontjait. "
                        + "A JSON-formátumú válaszok jól használhatók.",
                now.minusHours(5)
        );

        createMessage(
                "Demo Eszter",
                "demo.eszter@example.com",
                "Fejlesztési javaslat",
                "Érdemes lenne a jövőben további "
                        + "Forma–1-es szezonok eredményeivel "
                        + "bővíteni az adatbázist.",
                now.minusMinutes(15)
        );

        System.out.println(
                "[DEMO] 5 tesztuzenet letrehozva."
        );
    }

    private void createMessage(
            String name,
            String email,
            String subject,
            String content,
            LocalDateTime createdAt) {

        Message message = new Message();

        message.setName(name);
        message.setEmail(email);
        message.setSubject(subject);
        message.setContent(content);
        message.setCreatedAt(createdAt);

        messageRepository.save(message);
    }
}
