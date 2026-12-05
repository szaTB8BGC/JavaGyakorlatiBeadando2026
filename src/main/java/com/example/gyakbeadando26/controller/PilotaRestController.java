
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.entity.Pilota;
import com.example.gyakbeadando26.repository.PilotaRepository;
import com.example.gyakbeadando26.repository.EredmenyRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pilotak")
public class PilotaRestController {

    private final PilotaRepository pilotaRepository;
    private final EredmenyRepository eredmenyRepository;

    public PilotaRestController(
            PilotaRepository pilotaRepository,
            EredmenyRepository eredmenyRepository) {

        this.pilotaRepository = pilotaRepository;
        this.eredmenyRepository = eredmenyRepository;
    }

    // ========================================
    // GET - Összes pilóta lekérdezése
    // ========================================

    @GetMapping
    public List<Pilota> getAllPilotak() {

        return pilotaRepository
                .findAllByOrderByNevAsc();
    }

    // ========================================
    // GET - Egy pilóta lekérdezése
    // ========================================

    @GetMapping("/{az}")
    public ResponseEntity<?> getPilota(
            @PathVariable Integer az) {

        Pilota pilota = pilotaRepository
                .findById(az)
                .orElse(null);

        if (pilota == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "error",
                            "A pilóta nem található!"
                    ));
        }

        return ResponseEntity.ok(pilota);
    }

    // ========================================
    // POST - Új pilóta létrehozása
    // ========================================

    @PostMapping
    public ResponseEntity<?> createPilota(
            @RequestBody Pilota pilota) {

        List<String> errors = validatePilota(pilota);

        if (!errors.isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("errors", errors));
        }

        // Az azonosítót a MySQL generálja

        pilota.setAz(null);

        try {

            Pilota savedPilota =
                    pilotaRepository.saveAndFlush(pilota);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedPilota);

        } catch (DataIntegrityViolationException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "error",
                            "A pilóta mentése sikertelen!"
                    ));
        }
    }

    // ========================================
    // PUT - Pilóta adatainak módosítása
    // ========================================

    @PutMapping("/{az}")
    public ResponseEntity<?> updatePilota(

            @PathVariable Integer az,
            @RequestBody Pilota updatedPilota) {

        Pilota existingPilota = pilotaRepository
                .findById(az)
                .orElse(null);

        if (existingPilota == null) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "error",
                            "A pilóta nem található!"
                    ));
        }

        List<String> errors =
                validatePilota(updatedPilota);

        if (!errors.isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("errors", errors));
        }

        existingPilota.setNev(
                updatedPilota.getNev()
        );

        existingPilota.setNem(
                updatedPilota.getNem()
        );

        existingPilota.setSzuldat(
                updatedPilota.getSzuldat()
        );

        existingPilota.setNemzet(
                updatedPilota.getNemzet()
        );

        try {

            Pilota savedPilota =
                    pilotaRepository
                            .saveAndFlush(existingPilota);

            return ResponseEntity.ok(savedPilota);

        } catch (DataIntegrityViolationException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "error",
                            "A pilóta módosítása sikertelen!"
                    ));
        }
    }

    // ========================================
    // DELETE - Pilóta törlése
    // ========================================

    @DeleteMapping("/{az}")
    public ResponseEntity<?> deletePilota(
            @PathVariable Integer az) {

        if (!pilotaRepository.existsById(az)) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "error",
                            "A pilóta nem található!"
                    ));
        }

        // Kapcsolódó versenyeredmények védelme

        if (eredmenyRepository
                .existsByPilota_Az(az)) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "error",
                            "A pilóta nem törölhető, mert "
                                    + "versenyeredmények tartoznak hozzá!"
                    ));
        }

        try {

            pilotaRepository.deleteById(az);
            pilotaRepository.flush();

            return ResponseEntity.noContent().build();

        } catch (DataIntegrityViolationException e) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "error",
                            "A pilóta törlése sikertelen!"
                    ));
        }
    }

    // ========================================
    // Szerveroldali validáció
    // ========================================

    private List<String> validatePilota(Pilota pilota) {

        List<String> errors = new ArrayList<>();

        if (pilota.getNev() != null) {
            pilota.setNev(pilota.getNev().trim());
        }

        if (pilota.getNem() != null) {
            pilota.setNem(pilota.getNem().trim());
        }

        if (pilota.getNemzet() != null) {
            pilota.setNemzet(pilota.getNemzet().trim());
        }

        if (pilota.getNev() == null ||
                pilota.getNev().length() < 2 ||
                pilota.getNev().length() > 100) {

            errors.add(
                    "A név 2 és 100 karakter közötti lehet."
            );
        }

        if (!"F".equals(pilota.getNem()) &&
                !"N".equals(pilota.getNem())) {

            errors.add(
                    "A nem értéke kizárólag F vagy N lehet."
            );
        }

        if (pilota.getNemzet() == null ||
                pilota.getNemzet().length() < 2 ||
                pilota.getNemzet().length() > 50) {

            errors.add(
                    "A nemzetiség 2 és 50 karakter közötti lehet."
            );
        }

        if (pilota.getSzuldat() != null) {

            if (pilota.getSzuldat()
                    .isAfter(LocalDate.now())) {

                errors.add(
                        "A születési dátum nem lehet jövőbeli!"
                );
            }

            if (pilota.getSzuldat()
                    .isBefore(LocalDate.of(1800, 1, 1))) {

                errors.add(
                        "A születési dátum nem lehet 1800 előtti!"
                );
            }
        }

        return errors;
    }
}
