package com.pokemarket.controller;

import com.pokemarket.dto.PokemonResponse;
import com.pokemarket.dto.PokemonSellRequest;
import com.pokemarket.entity.User;
import com.pokemarket.entity.Rarity;
import com.pokemarket.service.PokemonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/pokemon")
@RequiredArgsConstructor
public class PokemonController {
    private final PokemonService pokemonService;

    // GET /api/v1/pokemon --> lista pokemon in vendita + filtri (pubblico)
    @GetMapping
    public ResponseEntity<List<PokemonResponse>> pokemonAvailable(
            @RequestParam (required = false) String name,
            @RequestParam (required = false) Integer dexNum,
            @RequestParam (required = false) Integer gen,
            @RequestParam (required = false) Rarity rarity,
            @RequestParam (required = false) String type,
            @RequestParam (required = false) BigDecimal minPrice,
            @RequestParam (required = false) BigDecimal maxPrice,
            @RequestParam (required = false) Boolean shiny
            ) {
        return ResponseEntity.ok(pokemonService.pokemonAvailable(name, dexNum, gen, rarity, type, minPrice, maxPrice, shiny));
    }

    // GET /api/v1/pokemon/{pokemonId} --> dettagli singolo pokemon (pubblico)
    @GetMapping(value = "/{pokemonId}")
    public ResponseEntity<PokemonResponse> pokemonDetails(
            @PathVariable long pokemonId
    ) {
        return ResponseEntity.ok(pokemonService.pokemonDetails(pokemonId));
    }

    // PATCH /api/v1/pokemon/{pokemonId}/sell --> metti in vendita un pokemon (proprietario)
    @PatchMapping(value = "/{pokemonId}/sell")
    public ResponseEntity<String> sellPokemon(
            @PathVariable long pokemonId,
            @RequestBody PokemonSellRequest request
    ) {
        return ResponseEntity.ok(pokemonService.sellPokemon(pokemonId, request));
    }

    // PATCH /api/v1/pokemon/{pokemonId}/withdraw --> rimuovi pokemon dalla vendita
    // da stato AVAILABLE a SOLD e mantiene lo stesso owner id
    @PatchMapping(value = "/{pokemonId}/withdraw")
    public ResponseEntity<String> retirePokemon(
            @PathVariable long pokemonId
    ) {
        return ResponseEntity.ok(pokemonService.retirePokemon(pokemonId));
    }

    // GET /api/v1/pokemon/box --> pokemon posseduti dall'utente autenticato (proprietario)
    @GetMapping(value = "/box")
    public ResponseEntity<List<PokemonResponse>> boxPokemon() {
        //recupero l'utente autenticato dal SecurityContextHolder
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        long userId = user.getUserId();
        return ResponseEntity.ok(pokemonService.boxPokemon(userId));
    }
}

