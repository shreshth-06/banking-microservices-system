package com.auth.service.main.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.auth.service.main.dto.LoginRequest;
import com.auth.service.main.dto.RegisterRequest;
import com.auth.service.main.entity.AuthUser;
import com.auth.service.main.repository.AuthUserRepository;


@Service
public class AuthService {

    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AuthUserRepository repository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {

        AuthUser user = new AuthUser();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        // BCrypt encryption
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole("USER");

        repository.save(user);

        return "User Registered Successfully";
    }

    public String login(LoginRequest request) {

        AuthUser user = repository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid Email"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException("Invalid Password");
        }

        return jwtService.generateToken(user);
    }
}