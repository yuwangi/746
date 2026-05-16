package com.example.news.controller;

import com.example.news.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/password")
    public String showChangePasswordForm() {
        return "user/password";
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 Principal principal,
                                 Model model) {
        
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "新密码与确认密码不一致");
            return "user/password";
        }

        String username = principal.getName();
        if (!userService.checkPassword(username, currentPassword)) {
            model.addAttribute("error", "当前密码错误");
            return "user/password";
        }

        try {
            userService.changePassword(username, newPassword);
            return "redirect:/login?logout=true";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "user/password";
        }
    }
}
