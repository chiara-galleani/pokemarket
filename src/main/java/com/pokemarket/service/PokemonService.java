package com.pokemarket.service;
import com.pokemarket.dto.PokemonResponse;
import com.pokemarket.dto.PokemonSellRequest;
import com.pokemarket.entity.*;
import com.pokemarket.repository.PokemonRepository;
import com.pokemarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PokemonService {
    private final PokemonRepository pokemonRepository;
    private final UserRepository userRepository;
    /*
    LOGICA PREZZI: calcola il prezzo finale del pokemon in base alla rarità e allo stato shiny
    se non è shiny restituisce il prezzo base della rarità,
    se è shiny applica il bonus percentuale sul prezzo
    */
    public BigDecimal calculatePrice(Rarity rarity, boolean shiny) {
        BigDecimal base = switch (rarity) {
            case BASIC -> new BigDecimal("50");
            case STAGE_1 -> new BigDecimal("150");
            case STAGE_2 -> new BigDecimal("300");
            case MYTHICAL -> new BigDecimal("1500");
            case LEGENDARY -> new BigDecimal("2500");
            case UBER -> new BigDecimal("5000");
        };
        //se non è shiny, restituisce direttamente il prezzo base
        if (!shiny) return base;

        //bonus percentuale shiny per rarità (es. 0.10 = +10%)
        BigDecimal bonus = switch (rarity) {
            case BASIC -> new BigDecimal("0.10");
            case STAGE_1 -> new BigDecimal("0.15");
            case STAGE_2 -> new BigDecimal("0.20");
            case MYTHICAL -> new BigDecimal("0.25");
            case LEGENDARY -> new BigDecimal("0.30");
            case UBER -> new BigDecimal("0.35");
        };
        //prezzo finale = base * (1 + bonus), arrotondato a due decimali
        return base.multiply(BigDecimal.ONE.add(bonus)).setScale(2, RoundingMode.HALF_UP);
    }

    //metodo per restituire la lista di pokemon messi in vendita (AVAILABLE = disponibili)
    public List<PokemonResponse> pokemonAvailable(String name, Integer dexNum, Integer gen, Rarity rarity, String type, BigDecimal minPrice, BigDecimal maxPrice, Boolean shiny) {
        //1. Recupero tutti i pokemon AVAILABLE dal repository
        List<Pokemon> pokemons = pokemonRepository.findByStatus(Status.AVAILABLE);

        //2. Converto in stream e applico i filtri uno per uno con .filter()
        // solo se il parametro non è null
        List<PokemonResponse> result = pokemons.stream()
                .filter(pokemon -> name == null || pokemon.getPokemonName().toLowerCase().contains(name.toLowerCase()))
                .filter(pokemon -> dexNum == null || pokemon.getPokedexNumber().equals(dexNum))
                .filter(pokemon -> gen == null || pokemon.getGeneration().equals(gen))
                .filter(pokemon -> rarity == null || pokemon.getRarity().equals(rarity))
                .filter(pokemon -> type == null || pokemon.getType1().equals(type) || Objects.equals(pokemon.getType2(), type)) //type1 non può essere null, type2 può essere null quindi uso Objects.equals()
                .filter(pokemon -> minPrice == null || pokemon.getPrice().compareTo(minPrice) >= 0)
                .filter(pokemon -> maxPrice == null || pokemon.getPrice().compareTo(maxPrice) <= 0)
                .filter(pokemon -> shiny == null || pokemon.isShiny() == shiny) //se shiny è null il filtro viene ignorato, altrimenti confronta il booleano del pokemon con quello passato
                //3. Converto ogni Pokemon in PokemonResponse
                .map(pokemon -> {
                    PokemonResponse response = new PokemonResponse();
                    response.setPokemonId(pokemon.getPokemonId());
                    response.setPokemonName(pokemon.getPokemonName());
                    response.setPokedexNumber(pokemon.getPokedexNumber());
                    response.setGeneration(pokemon.getGeneration());
                    response.setRarity(pokemon.getRarity());
                    response.setType1(pokemon.getType1());
                    response.setType2(pokemon.getType2());
                    response.setPrice(pokemon.getPrice());
                    response.setShiny(pokemon.isShiny());
                    response.setUserNickname(pokemon.getOwner().getNickname());
                    return response;
                })
                .collect(Collectors.toList());

        //4. Collezione e restituisco la lista
        return result;
    }

    //metodo per ottenere i dettagli di un singolo pokemon
    public PokemonResponse pokemonDetails(long pokemonId) {
        //Recupero il pokemon dal repository tramite id, verifico se esiste
        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new RuntimeException("Pokemon non trovato con id: " + pokemonId));

        //Converto il Pokemon in PokemonResponse
        PokemonResponse response = new PokemonResponse();
        response.setPokemonId(pokemon.getPokemonId());
        response.setPokemonName(pokemon.getPokemonName());
        response.setPokedexNumber(pokemon.getPokedexNumber());
        response.setGeneration(pokemon.getGeneration());
        response.setRarity(pokemon.getRarity());
        response.setType1(pokemon.getType1());
        response.setType2(pokemon.getType2());
        response.setPrice(pokemon.getPrice());
        response.setShiny(pokemon.isShiny());
        response.setUserNickname(pokemon.getOwner().getNickname());
        //Restituisco il DTO
        return response;
    }

    //metodo per vendere il pokemon
    public String sellPokemon(long pokemonId, PokemonSellRequest request) {
        //Recupera il pokemon tramite pokemonId
        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new RuntimeException("Pokemon non trovato con id: " + pokemonId));

        //Estrai l'utente autenticato dal SecurityContext
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        //Verifica che sia il proprietario, se non lo è lanci eccezione
        if (!currentUser.getUserId().equals(pokemon.getOwner().getUserId())) {
            throw new RuntimeException("Non autorizzato");
        }

        //Valida il prezzo, deve essere uguale o superiore al prezzo minimo calcolato da calculatePrice()
        BigDecimal minPrice = calculatePrice(pokemon.getRarity(), pokemon.isShiny());
        if (request.getPrice().compareTo(minPrice) < 0) { //con BigDecimal non posso usare gli operatori di confronto normali, per questo uso compareTo()
            throw new RuntimeException("Il prezzo non può essere inferiore al prezzo minimo: " + minPrice);
        }

        //Setta il nuovo prezzo e lo stato AVAILABLE
        pokemon.setPrice(request.getPrice());
        pokemon.setStatus(Status.AVAILABLE);

        //Salva e restituisci messaggio di conferma
        pokemonRepository.save(pokemon);
        return "Messa in vendita del pokemon avvenuta con successo";
    }

    //metodo per ritirare il pokemon dal mercato
    public String retirePokemon(long pokemonId) {
        //Verifico se il pokemon è presente, recuperandolo tramite id
        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new RuntimeException("Pokemon non trovato con id: " + pokemonId));

        //Estraggo il currentUser dal SecurityContext
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        //Controllo se l'utente è quello autenticato oppure un admin
        if (currentUser.getRole() == Role.ADMIN || Objects.equals(currentUser.getUserId(), pokemon.getOwner().getUserId())) {
            //Cambio stato da AVAILABLE a SOLD
            pokemon.setStatus(Status.SOLD);
        } else {
            throw new RuntimeException("Non autorizzato");
        }

        //Salvo e restituisco un messaggio di conferma
        pokemonRepository.save(pokemon);
        return "Pokemon ritirato dal mercato con successo";
    }

    //metodo per ottenere il box dei pokemon dell'utente
    public List<PokemonResponse> boxPokemon(long userId) {
        //Recupero utente per userId, verifico se esiste
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utente non trovato con id: " + userId));

        //Recupero tutti i pokemon dove owner = userId dal repository
        List<Pokemon> pokemons = pokemonRepository.findByOwner(user);

        //Converto la lista di entity Pokemon in una lista di PokemonResponse (DTO)
        List<PokemonResponse> result = pokemons.stream()
                .map(pokemon -> {
                    PokemonResponse response = new PokemonResponse();
                    response.setPokemonId(pokemon.getPokemonId());
                    response.setPokemonName(pokemon.getPokemonName());
                    response.setPokedexNumber(pokemon.getPokedexNumber());
                    response.setGeneration(pokemon.getGeneration());
                    response.setRarity(pokemon.getRarity());
                    response.setType1(pokemon.getType1());
                    response.setType2(pokemon.getType2());
                    response.setPrice(pokemon.getPrice());
                    response.setShiny(pokemon.isShiny());
                    response.setUserNickname(user.getNickname());
                    return response;
                })
                .collect(Collectors.toList());

        //Restituisco la lista
        return result;
    }
}
