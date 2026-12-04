
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.entity.Message;
import com.example.gyakbeadando26.repository.MessageRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class KapcsolatController {

    private final MessageRepository messageRepository;

    public KapcsolatController(
            MessageRepository messageRepository) {

        this.messageRepository = messageRepository;
    }

    // Kapcsolat oldal megjelenítése
    @GetMapping("/kapcsolat")
    public String kapcsolat() {
        return "kapcsolat";
    }

    // Kapcsolat űrlap feldolgozása
    @PostMapping("/kapcsolat")
    public String uzenetKuldes(

            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String subject,
            @RequestParam(defaultValue = "") String content,

            Model model,
            RedirectAttributes redirectAttributes) {

        // Felesleges szóközök eltávolítása
        name = name.trim();
        email = email.trim();
        subject = subject.trim();
        content = content.trim();

        List<String> errors = new ArrayList<>();

        // Név ellenőrzése
        if (name.length() < 2 || name.length() > 100) {
            errors.add(
                    "A név 2 és 100 karakter közötti lehet."
            );
        }

        // E-mail-cím ellenőrzése
        if (email.length() > 150 ||
                !email.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            errors.add(
                    "Adj meg egy érvényes e-mail-címet!"
            );
        }

        // Tárgy ellenőrzése
        if (subject.length() < 3 ||
                subject.length() > 200) {

            errors.add(
                    "A tárgy 3 és 200 karakter közötti lehet."
            );
        }

        // Üzenet ellenőrzése
        if (content.length() < 10 ||
                content.length() > 2000) {

            errors.add(
                    "Az üzenet 10 és 2000 karakter közötti lehet."
            );
        }

        // Hibás adatok esetén az űrlap újbóli megjelenítése
        if (!errors.isEmpty()) {

            model.addAttribute("errors", errors);

            model.addAttribute("name", name);
            model.addAttribute("email", email);
            model.addAttribute("subject", subject);
            model.addAttribute("content", content);

            return "kapcsolat";
        }

        // Új üzenet létrehozása
        Message message = new Message();

        message.setName(name);
        message.setEmail(email);
        message.setSubject(subject);
        message.setContent(content);

        // Üzenet mentése az adatbázisba
        messageRepository.save(message);

        // Sikeres mentés visszajelzése
        redirectAttributes.addFlashAttribute(
                "success",
                "Az üzeneted sikeresen elküldésre került!"
        );

        return "redirect:/kapcsolat";
    }
}
