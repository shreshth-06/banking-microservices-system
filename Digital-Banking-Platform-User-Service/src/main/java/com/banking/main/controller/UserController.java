package com.banking.main.controller;

import com.banking.main.dto.UserRequest;
import com.banking.main.dto.UserResponse;
import com.banking.main.entity.User;
import com.banking.main.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // CREATE USER
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Validated @RequestBody UserRequest request) {

        return ResponseEntity.ok(userService.createUser(request));
    }

    // GET USER
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {

        return ResponseEntity.ok(userService.getUser(id));
    }
}