package com.ecommerce.controller;

import com.ecommerce.model.dto.UserProfile;
import com.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfile> me() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfile> updateCurrent(@RequestBody UserProfile update) {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> listUsers() {
        return ResponseEntity.ok("Admin endpoint for listing users");
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateRoles(@PathVariable Long id) {
        return ResponseEntity.ok("Roles updated for user " + id);
    }
}
