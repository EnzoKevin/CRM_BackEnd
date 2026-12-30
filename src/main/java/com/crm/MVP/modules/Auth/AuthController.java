package com.crm.MVP.modules.Auth;

import com.crm.MVP.modules.Auth.DTO.AuthDtos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    public static final String SESSION_USER_ID = "NEXUS_USER_ID";

    private final AuthRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDtos.AuthResponse> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request, HttpServletRequest servletRequest) {
        String email = request.email().trim().toLowerCase();
        if (repository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        AuthUser user = new AuthUser(
                "usr_" + UUID.randomUUID(),
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                "agent",
                null);
        repository.save(user);
        HttpSession session = servletRequest.getSession(true);
        session.setAttribute(SESSION_USER_ID, user.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(user));
    }

    @PostMapping("/login")
    public AuthDtos.AuthResponse login(
            @Valid @RequestBody AuthDtos.LoginRequest request, HttpServletRequest servletRequest) {
        AuthUser user = repository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciais inválidas."));
        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
        }
        HttpSession session = servletRequest.getSession(true);
        session.setAttribute(SESSION_USER_ID, user.id());
        return toResponse(user);
    }

    @GetMapping("/me")
    public AuthDtos.AuthResponse me(HttpServletRequest servletRequest) {
        AuthUser user = currentUser(servletRequest);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão não autenticada.");
        }
        return toResponse(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest servletRequest) {
        HttpSession session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    private AuthUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(SESSION_USER_ID);
        return id == null ? null : repository.findById(id.toString());
    }

    private AuthDtos.AuthResponse toResponse(AuthUser user) {
        return new AuthDtos.AuthResponse(
                new AuthDtos.UserResponse(user.id(), user.name(), user.email(), user.role(), user.avatar()));
    }
}
