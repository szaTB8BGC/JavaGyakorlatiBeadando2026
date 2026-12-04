
package com.example.gyakbeadando26.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Controller1 {

    @GetMapping("/admin")
    public String adminPage() {
        return "admin";
    }
}
