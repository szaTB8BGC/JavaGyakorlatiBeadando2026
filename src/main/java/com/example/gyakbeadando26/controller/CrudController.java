
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.entity.Pilota;
import com.example.gyakbeadando26.repository.PilotaRepository;
import com.example.gyakbeadando26.repository.EredmenyRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/crud")
public class CrudController {

    private final PilotaRepository pilotaRepository;
    private final EredmenyRepository eredmenyRepository;

    public CrudController(
            PilotaRepository pilotaRepository,
            EredmenyRepository eredmenyRepository) {

        this.pilotaRepository = pilotaRepository;
        this.eredmenyRepository = eredmenyRepository;
    }

    // ========================================
    // READ - Pilóták listázása
    // ========================================

    @GetMapping
    public String listazas(Model model) {

        model.addAttribute(
                "pilotak",
                pilotaRepository.findAllByOrderByNevAsc()
        );

        model.addAttribute(
                "pilotakSzama",
                pilotaRepository.count()
        );

        return "crud";
    }

    // ========================================
    // CREATE - Új pilóta űrlapja
    // ========================================

    @GetMapping("/uj")
    public String ujPilota(Model model) {

        model.addAttribute("pilota", new Pilota());

        model.addAttribute(
                "oldalCim",
                "Új pilóta hozzáadása"
        );

        return "pilota-form";
    }

    // ========================================
    // UPDATE - Szerkesztési űrlap
    // ========================================

    @GetMapping("/szerkesztes/{az}")
    public String szerkesztes(
            @PathVariable Integer az,
            Model model,
            RedirectAttributes redirectAttributes) {

        Pilota pilota = pilotaRepository
                .findById(az)
                .orElse(null);

        if (pilota == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "A kiválasztott pilóta nem található!"
            );

            return "redirect:/crud";
        }

        model.addAttribute("pilota", pilota);

        model.addAttribute(
                "oldalCim",
                "Pilóta adatainak szerkesztése"
        );

        return "pilota-form";
    }

    // ========================================
    // CREATE és UPDATE - Adatok mentése
    // ========================================

    @PostMapping("/mentes")
    public String mentes(

            @RequestParam(required = false) Integer az,

            @RequestParam(defaultValue = "") String nev,

            @RequestParam(defaultValue = "") String nem,

            @RequestParam(defaultValue = "") String szuldat,

            @RequestParam(defaultValue = "") String nemzet,

            Model model,
            RedirectAttributes redirectAttributes) {

        nev = nev.trim();
        nem = nem.trim();
        szuldat = szuldat.trim();
        nemzet = nemzet.trim();

        List<String> errors = new ArrayList<>();

        LocalDate szuletesiDatum = null;

        // Név validálása

        if (nev.length() < 2 || nev.length() > 100) {

            errors.add(
                    "A név 2 és 100 karakter közötti lehet."
            );
        }

        // Nem validálása

        if (!nem.equals("F") && !nem.equals("N")) {

            errors.add(
                    "Válassz érvényes nemet!"
            );
        }

        // Nemzetiség validálása

        if (nemzet.length() < 2 ||
                nemzet.length() > 50) {

            errors.add(
                    "A nemzetiség 2 és 50 karakter közötti lehet."
            );
        }

        // Születési dátum validálása

        if (!szuldat.isEmpty()) {

            try {

                szuletesiDatum =
                        LocalDate.parse(szuldat);

                if (szuletesiDatum.isAfter(
                        LocalDate.now())) {

                    errors.add(
                            "A születési dátum nem lehet jövőbeli!"
                    );
                }

                if (szuletesiDatum.isBefore(
                        LocalDate.of(1800, 1, 1))) {

                    errors.add(
                            "A születési dátum nem lehet 1800 előtti!"
                    );
                }

            } catch (DateTimeParseException e) {

                errors.add(
                        "Érvénytelen dátumformátum!"
                );
            }
        }

        // Eldöntjük, hogy új vagy meglévő pilóta

        boolean ujPilota = az == null;

        Pilota pilota;

        if (ujPilota) {

            pilota = new Pilota();

        } else {

            pilota = pilotaRepository
                    .findById(az)
                    .orElse(null);

            if (pilota == null) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "A módosítani kívánt pilóta nem található!"
                );

                return "redirect:/crud";
            }
        }

        // Hibás adatok esetén az űrlap visszatöltése

        if (!errors.isEmpty()) {

            Pilota formPilota = new Pilota();

            formPilota.setAz(az);
            formPilota.setNev(nev);
            formPilota.setNem(nem);
            formPilota.setSzuldat(szuletesiDatum);
            formPilota.setNemzet(nemzet);

            model.addAttribute("errors", errors);
            model.addAttribute("pilota", formPilota);
            model.addAttribute("szuldatInput", szuldat);

            model.addAttribute(
                    "oldalCim",
                    ujPilota
                            ? "Új pilóta hozzáadása"
                            : "Pilóta adatainak szerkesztése"
            );

            return "pilota-form";
        }

        // Entitás adatainak beállítása

        pilota.setNev(nev);
        pilota.setNem(nem);
        pilota.setSzuldat(szuletesiDatum);
        pilota.setNemzet(nemzet);

        // Mentés az adatbázisba

        try {

            pilotaRepository.saveAndFlush(pilota);

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "A pilóta mentése adatbázishiba miatt sikertelen."
            );

            return "redirect:/crud";
        }

        if (ujPilota) {

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Az új pilóta sikeresen hozzáadásra került!"
            );

        } else {

            redirectAttributes.addFlashAttribute(
                    "success",
                    "A pilóta adatai sikeresen módosultak!"
            );
        }

        return "redirect:/crud";
    }

    // ========================================
    // DELETE - Pilóta törlése
    // ========================================

    @PostMapping("/torles/{az}")
    public String torles(

            @PathVariable Integer az,

            RedirectAttributes redirectAttributes) {

        Pilota pilota = pilotaRepository
                .findById(az)
                .orElse(null);

        if (pilota == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "A törölni kívánt pilóta nem található!"
            );

            return "redirect:/crud";
        }

        // Kapcsolódó versenyeredmények ellenőrzése

        if (eredmenyRepository.existsByPilota_Az(az)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "A pilóta nem törölhető, mert "
                            + "versenyeredmények tartoznak hozzá!"
            );

            return "redirect:/crud";
        }

        // Pilóta törlése

        try {

            pilotaRepository.deleteById(az);
            pilotaRepository.flush();

            redirectAttributes.addFlashAttribute(
                    "success",
                    "A pilóta sikeresen törlésre került!"
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "A pilóta kapcsolódó adatok miatt nem törölhető!"
            );
        }

        return "redirect:/crud";
    }
}
