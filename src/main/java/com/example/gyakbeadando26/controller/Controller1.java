package com.example.gyakbeadando26.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
@Controller
public class Controller1 {
    @GetMapping("/")
    public String home() {
        return "index";
    }
    @GetMapping("/user")
    public String userPage() {
        return "index";
    }
    @GetMapping("/admin")
    public String adminPage() {
        return "admin";
    }
}