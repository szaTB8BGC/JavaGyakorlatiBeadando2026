
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.repository.GpRepository;
import com.example.gyakbeadando26.repository.PilotaRepository;
import com.example.gyakbeadando26.repository.EredmenyRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class DiagramController {

    private final GpRepository gpRepository;
    private final PilotaRepository pilotaRepository;
    private final EredmenyRepository eredmenyRepository;

    public DiagramController(
            GpRepository gpRepository,
            PilotaRepository pilotaRepository,
            EredmenyRepository eredmenyRepository) {

        this.gpRepository = gpRepository;
        this.pilotaRepository = pilotaRepository;
        this.eredmenyRepository = eredmenyRepository;
    }

    @GetMapping("/diagram")
    public String diagram(Model model) {

        // 1. Pilóták győzelmeinek száma

        List<Object[]> gyozelmek =
                eredmenyRepository
                        .findGyozelmekPilotonkent();

        List<String> gyozelemNevek = new ArrayList<>();
        List<Long> gyozelemDarabok = new ArrayList<>();

        for (Object[] sor : gyozelmek.stream()
                .limit(10).toList()) {

            gyozelemNevek.add(
                    String.valueOf(sor[0])
            );

            gyozelemDarabok.add(
                    ((Number) sor[1]).longValue()
            );
        }

        // 2. Pilóták nemzetiség szerinti megoszlása

        List<Object[]> nemzetisegek =
                pilotaRepository
                        .findPilotakNemzetisegSzerint();

        List<String> nemzetisegNevek = new ArrayList<>();
        List<Long> nemzetisegDarabok = new ArrayList<>();

        long egyeb = 0;

        for (int i = 0; i < nemzetisegek.size(); i++) {

            Object[] sor = nemzetisegek.get(i);

            String nemzet = sor[0] != null
                    ? sor[0].toString()
                    : "Ismeretlen";

            long darab =
                    ((Number) sor[1]).longValue();

            if (i < 9) {

                nemzetisegNevek.add(nemzet);
                nemzetisegDarabok.add(darab);

            } else {

                egyeb += darab;
            }
        }

        if (egyeb > 0) {

            nemzetisegNevek.add("Egyéb");
            nemzetisegDarabok.add(egyeb);
        }

        // 3. Nagydíjak száma évenként

        List<Object[]> nagydijak =
                gpRepository.findNagydijakEvenkent();

        List<String> evszamok = new ArrayList<>();
        List<Long> nagydijDarabok = new ArrayList<>();

        for (Object[] sor : nagydijak) {

            evszamok.add(
                    String.valueOf(sor[0])
            );

            nagydijDarabok.add(
                    ((Number) sor[1]).longValue()
            );
        }

        // Adatok továbbítása a HTML-sablonnak

        model.addAttribute(
                "gyozelemNevek", gyozelemNevek
        );

        model.addAttribute(
                "gyozelemDarabok", gyozelemDarabok
        );

        model.addAttribute(
                "nemzetisegNevek", nemzetisegNevek
        );

        model.addAttribute(
                "nemzetisegDarabok", nemzetisegDarabok
        );

        model.addAttribute(
                "evszamok", evszamok
        );

        model.addAttribute(
                "nagydijDarabok", nagydijDarabok
        );

        // Összesített statisztikák

        model.addAttribute(
                "pilotakSzama",
                pilotaRepository.count()
        );

        model.addAttribute(
                "nagydijakSzama",
                gpRepository.count()
        );

        model.addAttribute(
                "eredmenyekSzama",
                eredmenyRepository.count()
        );

        return "diagram";
    }
}
