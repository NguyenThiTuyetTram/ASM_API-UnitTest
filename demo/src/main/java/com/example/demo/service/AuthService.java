package com.example.demo.service;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.RequestResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;


@Service
public class AuthService {
    private final UserRepository userRepo;
    private final JwtService jwt;

    public AuthService(UserRepository userRepo, JwtService jwt) {
        this.userRepo = userRepo;
        this.jwt = jwt;
    }

    @Transactional
    public RequestResponse register(RegisterRequest req) {
        if (userRepo.existsByUsername(req.username()))
            throw new RuntimeException("Username already exists");

        User u = new User();
        u.setUsername(req.username());
        u.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt()));
        u.setRole(req.role() == null ? Role.USER : req.role());
        User savedUser = userRepo.save(u);

        return new RequestResponse(savedUser.getUsername(), savedUser.getRole().toString());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest req) {
        User u = userRepo.findByUsername(req.username())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!BCrypt.checkpw(req.password(), u.getPasswordHash()))
            throw new RuntimeException("Invalid credentials");

        return new AuthResponse(jwt.generateToken(u));
    }
}
