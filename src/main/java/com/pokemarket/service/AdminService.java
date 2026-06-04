package com.pokemarket.service;

import com.pokemarket.dto.*;
import com.pokemarket.entity.*;
import com.pokemarket.repository.PokemonRepository;
import com.pokemarket.repository.TransactionRepository;
import com.pokemarket.repository.UserRepository;
import com.pokemarket.repository.WishlistRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {
    //repository per poter accedere alle rispettive tabelle nel database
    private final UserRepository userRepository;
    private final PokemonRepository pokemonRepository;
    private final TransactionRepository transactionRepository;
    private final WishlistRepository wishlistRepository;
    private final PokemonService pokemonService;

    //Cambia il ruolo di un utente (es. Da USER ad ADMIN)
    //Lancia RuntimeException se l'utente non esiste
    public String updateRole(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utente non trovato con id: " + userId));
        user.setRole(role); //aggiorna il ruolo in memoria
        userRepository.save(user); //persiste la modifica nel database
        return "Ruolo aggiornato: " + user.getNickname() + " è ora " + role.name();
    }

    //Restituisce tutti gli utenti registrati come lista di DTO
    //Usa lo stream per trasformare ogni User in UserProfileResponse tramite il metodo privato
    public List<UserProfileResponse> getAllUsers() {
        List<User> users = userRepository.findAll(); //recupera tutti gli utenti dal database
        return users.stream()
                .map(this::mapToUserProfileResponse) //per ogni User chiama il metodo privato di mappatura
                .collect(Collectors.toList()); //raccoglie i risultati di una List
    }

    //metodo privato per mappare User in UserProfileResponse
    private UserProfileResponse mapToUserProfileResponse(User user) {
        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getUserId()); //id univoco utente
        response.setFirstname(user.getFirstname()); //nome utente
        response.setLastname(user.getLastname()); //cognome utente
        response.setEmail(user.getEmail()); //email univoca
        response.setNickname(user.getNickname()); //nickname univoco
        response.setRole(user.getRole()); //ruolo (USER o ADMIN)
        response.setWallet(user.getWallet()); //saldo disponibile
        return response;
    }

    //Restituisce i dettagli di un singolo utente come DTO
    public UserProfileResponse getUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utente non trovato con id: " + userId));
        return mapToUserProfileResponse(user); //converte e restituisce direttamente
    }

    //Forza il cambio di stato di un Pokemon (AVAILABLE, SOLD)
    public String updateStatusPokemon(Long pokemonId, Status status) {
        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new RuntimeException("Pokemon non trovato con id: " + pokemonId));
        pokemon.setStatus(status); //aggiorna lo stato in memoria
        pokemonRepository.save(pokemon); //persiste la modifica nel database
        return "Status aggiornato: " + pokemon.getPokemonName() + " è ora " + status.name();
    }

    //Restituisce tutte le transazioni (storico transazioni)
    public List<TransactionResponse> getAllTransactions() {
        List<Transaction> transactions = transactionRepository.findAll();
        return transactions.stream()
                .map(this::mapToTransactionResponse) //per ogni Transaction chiama il metodo privato di mappatura
                .collect(Collectors.toList());
    }

    //metodo privato per mappare Transaction in TransactionResponse
    private TransactionResponse mapToTransactionResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setTransactionId(transaction.getTransactionId());
        response.setNicknameSeller(transaction.getSeller().getNickname());
        response.setNicknameBuyer(transaction.getBuyer().getNickname());
        response.setPokemonName(transaction.getPokemon().getPokemonName());
        response.setPokedexNumber(transaction.getPokemon().getPokedexNumber());
        response.setTransactionDate(transaction.getTransactionDate());
        response.setTransactionPrice(transaction.getTransactionPrice());
        return response;
    }

    @Transactional //garantisce che le operazioni vengano svolte come un blocco unico
    //Elimina l'utente e gestisce le chiavi esterne
    public String deleteUser(Long userId) {
        //1. Verifica che l'utente esista
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utente non trovato con id: " + userId));

        //2. Gestisci i pokemon dell'utente (cambio proprietario = admin + prezzo base per rarità)
        User admin = userRepository.findByNickname("admin")
                .orElseThrow(() -> new RuntimeException("Utente con nickname 'admin' non trovato"));

        //lista di pokemon in base al proprietario
        List<Pokemon> pokemon = pokemonRepository.findByOwner(user);
        for (Pokemon p : pokemon) {
            p.setOwner(admin); //setta l'admin come proprietario
            p.setStatus(Status.AVAILABLE); //converte lo status del pokemon in AVAILABLE pronto per la vendita
            p.setPrice(pokemonService.calculatePrice(p.getRarity(), p.isShiny())); //setto il prezzo del pokemon basandomi sui prezzi base e se è shiny o no
            pokemonRepository.save(p); //salvo le modifiche effettuate al pokemon
        }

        //3. Svuoto i preferiti dell'utente
        wishlistRepository.deleteByUser(user);

        //4. Elimino l'utente
        userRepository.delete(user);

        //5. Restituisci messaggio di conferma
        return "Utente eliminato con successo";
    }

    //metodo per aggiungere un singolo pokemon con status AVAILABLE
    public PokemonAddResponse addPokemon(PokemonRequest request) {
        //recupero l'admin
        User admin = userRepository.findByNickname("admin")
                .orElseThrow(() -> new RuntimeException("Admin non trovato"));

        //creo il pokemon
        Pokemon pokemon = Pokemon.builder()
                .pokemonName(request.getPokemonName())
                .pokedexNumber(request.getPokedexNumber())
                .generation(request.getGeneration())
                .type1(request.getType1())
                .type2(request.getType2())
                .rarity(request.getRarity())
                .status(Status.AVAILABLE)
                .price(pokemonService.calculatePrice(request.getRarity(), request.isShiny())) //calcolo il prezzo base in base alla rarità e se è shiny
                .shiny(request.isShiny())
                .owner(admin)
                .build();

        //salvo il pokemon nel database
        Pokemon savedPokemon = pokemonRepository.save(pokemon);

        //restituisco il messaggio di conferma + pokemonId (PokemonAddResponse)
        return PokemonAddResponse.builder()
                .pokemonId(savedPokemon.getPokemonId())
                .message("Pokemon aggiunto con successo")
                .build();
    }

    @Transactional
    //metodo per eliminare un pokemon e gestire le chiavi esterne
    public String deletePokemon(long pokemonId) {
        //1. Verifica che il pokemon esista
        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new RuntimeException("Pokemon non trovato con id: " + pokemonId));

        //2. Gestione wishlist - elimino i record che puntano a quel pokemon
        wishlistRepository.deleteByPokemon(pokemon);

        //3. Elimino pokemon - le transazioni si settano a null automaticamente
        pokemonRepository.delete(pokemon);

        //4. Restituisce un messaggio di conferma
        return "Pokemon eliminato con successo";
    }

    public String updatePokemon(long pokemonId, PokemonUpdateRequest request) {
        // verifica che il pokemon esista
        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new RuntimeException("Pokemon non trovato con id: " + pokemonId));

        //per ogni campo della request se non è null lo aggiorni sul pattern
        if (request.getPokemonName() != null) {
            pokemon.setPokemonName(request.getPokemonName()); //ottengo il nome pokemon dalla richiesta
        }

        if (request.getPokedexNumber() != null) {
            pokemon.setPokedexNumber(request.getPokedexNumber()); //ottengo il numero del pokedex dalla richiesta
        }

        if (request.getGeneration() != null) {
            pokemon.setGeneration(request.getGeneration()); //ottengo la generazione dalla richiesta
        }

        if (request.getType1() != null) {
            pokemon.setType1(request.getType1()); //ottengo primo tipo dalla richiesta
        }

        if (request.getType2() != null) {
            pokemon.setType2(request.getType2()); //ottengo il secondo tipo dalla richiesta
        }

        if (request.getRarity() != null) {
            pokemon.setRarity(request.getRarity()); //ottengo la rarità dalla richiesta
            //se la rarità è stata modificata, ricalcola il prezzo con calculatePrice(), perché il prezzo dipende dalla rarità e dall'isShiny
            BigDecimal newPrice = pokemonService.calculatePrice(request.getRarity(), pokemon.isShiny());
            pokemon.setPrice(newPrice);
        }

        //salva e restituisce messaggio di conferma
        pokemonRepository.save(pokemon);
        return "Pokemon modificato con successo";
    }
}
