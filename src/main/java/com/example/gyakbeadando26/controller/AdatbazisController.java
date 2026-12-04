
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.repository.GpRepository;
import com.example.gyakbeadando26.repository.PilotaRepository;
import com.example.gyakbeadando26.repository.EredmenyRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdatbazisController {

    private final GpRepository gpRepository;
    private final PilotaRepository pilotaRepository;
    private final EredmenyRepository eredmenyRepository;

    public AdatbazisController(
            GpRepository gpRepository,
            PilotaRepository pilotaRepository,
            EredmenyRepository eredmenyRepository) {

        this.gpRepository = gpRepository;
        this.pilotaRepository = pilotaRepository;
        this.eredmenyRepository = eredmenyRepository;
    }

    @GetMapping("/adatbazis")
    public String adatbazis(Model model) {

        model.addAttribute(
                "nagydijak",
                gpRepository.findAllByOrderByDatumDesc()
        );

        model.addAttribute(
                "pilotak",
                pilotaRepository.findAllByOrderByNevAsc()
        );

        model.addAttribute(
                "eredmenyek",
                eredmenyRepository.findAllByOrderByGp_DatumDesc()
        );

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

        return "adatbazis";
    }
}
