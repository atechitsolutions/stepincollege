package com.stepincollege.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthService.AccountResponse register(@Valid @RequestBody RegisterRequest body,
                                                HttpServletRequest request, HttpServletResponse response) {
        if (!body.password().equals(body.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "passwords_do_not_match");
        }
        return auth.register(body.name(), body.email(), body.password(), body.goal(), request, response);
    }

    @PostMapping("/login")
    public AuthService.AccountResponse login(@Valid @RequestBody LoginRequest body,
                                              HttpServletRequest request, HttpServletResponse response) {
        return auth.login(body.email(), body.password(), request, response);
    }

    @GetMapping("/me")
    public ResponseEntity<?> currentAccount(HttpServletRequest request) {
        try {
            return ResponseEntity.ok(auth.currentAccount(request));
        } catch (ResponseStatusException error) {
            if (error.getStatusCode().value() == HttpStatus.UNAUTHORIZED.value()) {
                return ResponseEntity.ok(Map.of("authenticated", false));
            }
            throw error;
        }
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        auth.logout(request, response);
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 10, max = 72) String password,
            @NotBlank @Size(min = 10, max = 72) String confirmPassword,
            @NotBlank @Size(max = 500) String goal) {}

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 10, max = 72) String password) {}
}
