package org.example.emarketplace.controller;

import jakarta.servlet.http.HttpSession;
import org.example.emarketplace.model.User;
import org.example.emarketplace.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterPage(HttpSession session) {
        if (session.getAttribute("currentUser") != null) return "redirect:/items";
        return "register";
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String birthday,
                               Model model) {
        try {
            if (birthday == null || birthday.trim().isEmpty()) {
                throw new IllegalArgumentException("Birthday is required!");
            }

            userService.registerUser(username, email, password, birthday);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        } catch (Exception e) {
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {
        if (session.getAttribute("currentUser") != null) return "redirect:/items";
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String identifier,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {
        try {
            User user = userService.login(identifier, password);
            session.setAttribute("currentUser", user);
            return "redirect:/items";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/items";
    }
}