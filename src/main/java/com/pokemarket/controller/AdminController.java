package com.pokemarket.controller;

import com.pokemarket.dto.*;
import com.pokemarket.entity.Pokemon;
import com.pokemarket.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    //il controller delega tutta la logica all'AdminService
    private final AdminService adminService;

    // GET /api/v1/admin/users --> lista di tutti gli utenti registrati
    @GetMapping(value = "/users")
    //Utilizza UserProfileResponse (DTO) invece di User per non esporre la password
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // GET /api/v1/admin/users/{userId} --> dettagli singolo utente
    @GetMapping(value = "/users/{userId}")
    public ResponseEntity<UserProfileResponse> getUser(
            @PathVariable Long userId //estrae l'userId direttamente dall'URL
    ) {
        return ResponseEntity.ok(adminService.getUser(userId));
    }

    // DELETE /api/v1/admin/users/{userId} --> elimina utente
    @DeleteMapping(value = "/users/{userId}")
    //Restituisce un messaggio di conferma come stringa
    // la logica di cascata (pokemon, wishlist) è gestita nel service
    public ResponseEntity<String> deleteUser(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(adminService.deleteUser(userId));
    }

    // PATCH /api/v1/admin/users/{userId}/role --> cambia ruolo utente (es. da USER a ADMIN)
    @PatchMapping(value = "/users/{userId}/role")
    public ResponseEntity<String> updateRole(
            @PathVariable Long userId, //estrae userId dall'URL
            @RequestBody RoleUpdateRequest request //de-serializza il body JSON della richiesta in RoleUpdateRequest
    ) {
        return ResponseEntity.ok(adminService.updateRole(userId, request.getRole()));
    }

    // PATCH /api/v1/admin/pokemon/{pokemonId}/status --> forza cambio di stato (AVAILABLE, SOLD)
    @PatchMapping(value = "/pokemon/{pokemonId}/status")
    //StatusUpdateRequest contiene il nuovo status da assegnare al pokemon
    public ResponseEntity<String> updateStatusPokemon(
            @PathVariable Long pokemonId, //estrae pokemonId dall'URL
            @RequestBody StatusUpdateRequest request //de-serializza il body JSON della richiesta in StatusUpdateRequest
    ) {
        return ResponseEntity.ok(adminService.updateStatusPokemon(pokemonId, request.getStatus()));
    }

    // GET /api/v1/admin/transactions --> restituisce tutte le transazioni
    @GetMapping(value = "/transactions")
    //Usa TransactionResponse (DTO) che include nickname di venditore/acquirente
    // e nome/numPokedex del pokemon invece che i soliti id numerici
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        return ResponseEntity.ok(adminService.getAllTransactions());
    }

    // POST /api/v1/admin/pokemon --> aggiunge un pokemon al DB
    @PostMapping(value = "/pokemon")
    public ResponseEntity<PokemonAddResponse> addPokemon(
            @RequestBody PokemonRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addPokemon(request));
    }

    // DELETE /api/v1/admin/pokemon/{pokemonId} --> rimuove un pokemon dal DB
    @DeleteMapping(value = "/pokemon/{pokemonId}")
    public ResponseEntity<String> deletePokemon(
            @PathVariable long pokemonId
    ) {
        return ResponseEntity.ok(adminService.deletePokemon(pokemonId));
    }

    // PATCH /api/v1/admin/pokemon/{pokemonId} --> modifica dati dei pokemon
    @PatchMapping(value = "/pokemon/{pokemonId}")
    public ResponseEntity<String> updatePokemon(
            @PathVariable long pokemonId,
            @RequestBody PokemonUpdateRequest request
    ) {
        return ResponseEntity.ok(adminService.updatePokemon(pokemonId, request));
    }
}
