package com.pokemarket.service;

import com.pokemarket.config.JwtService;
import com.pokemarket.dto.AuthenticationRequest;
import com.pokemarket.dto.AuthenticationResponse;
import com.pokemarket.dto.RegisterRequest;
import com.pokemarket.dto.RegisterResponse;
import com.pokemarket.entity.Role;
import com.pokemarket.entity.User;
import com.pokemarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public RegisterResponse register(RegisterRequest request) {
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email già registrata: " + request.getEmail());
        }
        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .nickname(request.getNickname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .wallet(new BigDecimal("1000.00")) //parto da 1000 crediti iniziali quando mi registro
                .build();
        repository.save(user);
        return RegisterResponse.builder()
                .message("Registrazione effettuata con successo")
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .message("Login effettuato con successo")
                .build();
    }
}
