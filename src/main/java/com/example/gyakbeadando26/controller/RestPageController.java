
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.repository.PilotaRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RestPageController {

    private final PilotaRepository pilotaRepository;

    public RestPageController(
            PilotaRepository pilotaRepository) {

        this.pilotaRepository = pilotaRepository;
    }

    @GetMapping("/rest")
    public String restPage(Model model) {

        model.addAttribute(
                "pilotakSzama",
                pilotaRepository.count()
        );

        return "rest";
    }
}
