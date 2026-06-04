package com.pokemarket.controller;

import com.pokemarket.dto.*;
import com.pokemarket.entity.User;
import com.pokemarket.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService service;

    // POST /api/v1/auth/register --> registrazione utente
    @PostMapping(value = "/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.ok(service.register(request));
    }

    // POST /api/v1/auth/authenticate --> login utente
    @PostMapping(value = "/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @RequestBody AuthenticationRequest request
    ) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    // GET /api/v1/auth/me --> profilo dell'utente autenticato
    @GetMapping(value = "/me")
    public ResponseEntity<UserProfileResponse> userProfile() {
        //recupera l'utente autenticato dal SecurityContextHolder
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        //crea il DTO di risposta con solo i campi da esporre al client
        //non si restituisce direttamente User per evitare di esporre la password
        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getUserId()); //id univoco utente
        response.setFirstname(user.getFirstname()); //nome
        response.setLastname(user.getLastname()); //cognome
        response.setEmail(user.getEmail()); //email univoca
        response.setNickname(user.getNickname()); //nickname univoco
        response.setRole(user.getRole()); //ruolo (USER o ADMIN)
        response.setWallet(user.getWallet()); //saldo disponibile

        //restituisce 200 OK con il DTO nel body
        return ResponseEntity.ok(response);
    }
}
