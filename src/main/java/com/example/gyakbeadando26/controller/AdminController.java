
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.repository.GpRepository;
import com.example.gyakbeadando26.repository.PilotaRepository;
import com.example.gyakbeadando26.repository.EredmenyRepository;
import com.example.gyakbeadando26.repository.MessageRepository;
import com.example.gyakbeadando26.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

@Controller
public class AdminController {

    private final GpRepository gpRepository;
    private final PilotaRepository pilotaRepository;
    private final EredmenyRepository eredmenyRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public AdminController(
            GpRepository gpRepository,
            PilotaRepository pilotaRepository,
            EredmenyRepository eredmenyRepository,
            MessageRepository messageRepository,
            UserRepository userRepository) {

        this.gpRepository = gpRepository;
        this.pilotaRepository = pilotaRepository;
        this.eredmenyRepository = eredmenyRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/admin")
    public String adminPage(Model model) {

        // Pilóták száma

        model.addAttribute(
                "pilotakSzama",
                pilotaRepository.count()
        );

        // Nagydíjak száma

        model.addAttribute(
                "nagydijakSzama",
                gpRepository.count()
        );

        // Versenyeredmények száma

        model.addAttribute(
                "eredmenyekSzama",
                eredmenyRepository.count()
        );

        // Beérkezett üzenetek száma

        model.addAttribute(
                "uzenetekSzama",
                messageRepository.count()
        );

        // Regisztrált felhasználók száma

        model.addAttribute(
                "felhasznalokSzama",
                userRepository.count()
        );

        // Legutóbbi öt üzenet

        model.addAttribute(
                "legutobbiUzenetek",
                messageRepository
                        .findTop5ByOrderByCreatedAtDescIdDesc()
        );

        // Aktuális szerveridő

        model.addAttribute(
                "aktualisIdo",
                LocalDateTime.now()
        );

        return "admin";
    }
}
