
package com.example.gyakbeadando26.controller;

import com.example.gyakbeadando26.repository.MessageRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UzenetekController {

    private final MessageRepository messageRepository;

    public UzenetekController(
            MessageRepository messageRepository) {

        this.messageRepository = messageRepository;
    }

    @GetMapping("/messages")
    public String messages(Model model) {

        model.addAttribute(
                "messages",
                messageRepository
                        .findAllByOrderByCreatedAtDescIdDesc()
        );

        model.addAttribute(
                "messageCount",
                messageRepository.count()
        );

        return "messages";
    }
}
