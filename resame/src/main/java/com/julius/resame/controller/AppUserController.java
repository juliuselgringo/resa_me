package com.julius.resame.controller;

import com.julius.resame.service.AppUserService;
import com.julius.resame.dto.AppUserResponse;
import com.julius.resame.dto.AppUserRequest;
import com.julius.resame.model.AppUser;
import com.julius.resame.dto.AppUserUpdateRequest;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import lombok.RequiredArgsConstructor;

import jakarta.validation.Valid;

@RestController 
@RequiredArgsConstructor 
@RequestMapping("/api/users")
public class AppUserController {
    private final AppUserService appUserService;

    // GET /api/users -> liste de tous les utilisateurs
    @GetMapping
    public List<AppUserResponse> getAllUsers() {
        return appUserService.getAllUsers();
    }

    // GET /api/users/{userId} -> récupérer un utilisateur par son ID
    @GetMapping("/{userId}")
    public AppUserResponse getUserById(@PathVariable Long userId) {
        return appUserService.getUserById(userId);
    }

    // GET /api/users/email/{email} -> récupérer un utilisateur par son email
    @GetMapping("/email/{email}")
    public AppUserResponse getUserByEmail(@PathVariable String email) {
        return appUserService.getUserByEmail(email);
    }

    // POST /api/users -> créer un nouvel utilisateur
    @PostMapping
    public AppUserResponse createUser(@Valid @RequestBody AppUserRequest appUserRequest) {
        return appUserService.createUser(appUserRequest);
    }

    // PUT /api/users/{userId} -> mettre à jour un utilisateur par son ID
    @PutMapping("/{userId}")
    public AppUserResponse updateUser(@PathVariable Long userId, @Valid @RequestBody AppUserUpdateRequest appUserUpdateRequest, @AuthenticationPrincipal AppUser currentUser) {
        return appUserService.updateUser(userId, appUserUpdateRequest, currentUser);
    }

    // DELETE /api/users/{userId} -> supprimer un utilisateur par son ID
    @DeleteMapping("/{userId}")
    public void deleteUser(@PathVariable Long userId, @AuthenticationPrincipal AppUser currentUser) {
        appUserService.deleteUser(userId, currentUser);
    }

}