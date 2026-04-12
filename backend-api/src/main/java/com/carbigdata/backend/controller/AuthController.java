package com.carbigdata.backend.controller;

import com.carbigdata.backend.dto.auth.LoginRequest;
import com.carbigdata.backend.dto.auth.LoginResponse;
import com.carbigdata.backend.exception.BusinessException;
import com.carbigdata.backend.security.JwtService;
import com.carbigdata.backend.security.SecurityProperties;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;
    private final SecurityProperties securityProperties;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        boolean usernameValido = securityProperties.getUsername().equals(request.username());
        boolean passwordValida = securityProperties.getPassword().equals(request.password());

        if (!usernameValido || !passwordValida) {
            throw new BusinessException("Usuário ou senha inválidos.");
        }

        String token = jwtService.generateToken(request.username());

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpiration()
        );
    }
}