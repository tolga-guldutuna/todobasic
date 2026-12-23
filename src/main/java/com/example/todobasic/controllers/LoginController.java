package com.example.todobasic.controllers;

import com.example.todobasic.dto.Userdto;
import com.example.todobasic.services.UserService;
import org.springframework.dao.DataIntegrityViolationException;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;


/**
 * Created on February, 2021
 *
 * @author tolga
 */

@Controller
public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("authenticated")
    public boolean authenticated(Principal principal) {
        return principal != null;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new Userdto());
        return "register";
    }

    @PostMapping("/register")
    public String registerNewUser(@ModelAttribute("user") @Valid Userdto userdto,
                                  BindingResult result) {
        if (result.hasErrors()) {
            return "register";
        }

        if (!userdto.getPassword().equals(userdto.getMatchingPassword())) {
            result.rejectValue("password", "", "Password not matching");
            return "register";
        }

        if (userdto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            result.rejectValue("password", "password.length", "Password must be at most 72 bytes");
            return "register";
        }

        if (userService.existsByUsername(userdto.getUsername())) {
            result.rejectValue("username", "username.exists", "Username already registered");
            return "register";
        }

        try {
            userService.create(userdto);
        } catch (DataIntegrityViolationException ex) {
            if (!userService.existsByUsername(userdto.getUsername())) {
                throw ex;
            }
            result.rejectValue("username", "username.exists", "Username already registered");
            return "register";
        }

        return "redirect:/login";
    }
}
