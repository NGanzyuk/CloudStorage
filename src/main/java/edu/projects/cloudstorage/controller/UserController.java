package edu.projects.cloudstorage.controller;

import edu.projects.cloudstorage.model.User;
import edu.projects.cloudstorage.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(Authentication auth) {
        String username = auth.getName();
        User user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(@Valid @RequestBody User updatedUser, Authentication auth) {
        String username = auth.getName();
        User user = userService.updateProfile(username, updatedUser);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/home")
    public String showHomePage(Authentication auth) {
        return "home";
    }
}