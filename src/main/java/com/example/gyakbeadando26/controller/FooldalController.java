
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.repository.GpRepository;
import com.example.gyakbeadando26.repository.PilotaRepository;
import com.example.gyakbeadando26.repository.EredmenyRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FooldalController {

    private final GpRepository gpRepository;
    private final PilotaRepository pilotaRepository;
    private final EredmenyRepository eredmenyRepository;

    public FooldalController(
            GpRepository gpRepository,
            PilotaRepository pilotaRepository,
            EredmenyRepository eredmenyRepository) {

        this.gpRepository = gpRepository;
        this.pilotaRepository = pilotaRepository;
        this.eredmenyRepository = eredmenyRepository;
    }

    @GetMapping({"/", "/user"})
    public String fooldal(Model model) {

        model.addAttribute(
                "nagydijakSzama",
                gpRepository.count()
        );

        model.addAttribute(
                "pilotakSzama",
                pilotaRepository.count()
        );

        model.addAttribute(
                "eredmenyekSzama",
                eredmenyRepository.count()
        );

        return "index";
    }
}
