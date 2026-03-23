package com.example.scheduler.Controller;

import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserEntryController {

    @PostMapping("/select-user")
    public String saveUserIdToSession(HttpSession session, @RequestParam("selectedUserId") UUID selectedUserId) {
        session.setAttribute("selectedUserId", selectedUserId);
        return "redirect:/show-user-entry";
    }

    @GetMapping("/show-user-entry")
    public String showUserEntryPage(HttpSession session, Model model) {
        UUID selectedUserId = (UUID) session.getAttribute("selectedUserId");
        model.addAttribute("selectedUserId", selectedUserId);
        return "user_entry";
    }
}
