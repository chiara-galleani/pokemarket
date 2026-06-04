package com.pokemarket.seeder;

import com.pokemarket.entity.*;
import com.pokemarket.repository.PokemonRepository;
import com.pokemarket.repository.UserRepository;
import com.pokemarket.service.PokemonService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;


@Component //registra la classe come bean in Spring
@RequiredArgsConstructor //Lombok: genera costruttore con i campi final
/*
DatabaseSeeder - popola il database al primo avvio dell'applicazione
Serve per creare l'utente amministratore di sistema (negozio ufficiale)
Popolare il catalogo iniziale con un pokemon per ogni rarità
Calcolare prezzo base e bonus shiny per ogni pokemon
Il seeder è idempotente: se il database è già popolato non fa nulla
 */
public class DatabaseSeeder implements CommandLineRunner {
    //repository per accedere alle tabelle User e Pokemon nel database
    private final UserRepository userRepository;
    private final PokemonRepository pokemonRepository;
    //PasswordEncoder usato per hashare la password con BCrypt
    private final PasswordEncoder passwordEncoder;

    //generatore di numeri casuali per determinare se un pokemon è shiny
    private final Random random = new Random();

    //Richiamo il PokemonService per implementare la formula di calcolo del prezzo
    //data la rarità come base e con un bonus se shiny
    private final PokemonService pokemonService;

    /*
    Metodo eseguito automaticamente da Spring Boot all'avvio
    Controlla se il database è già popolato prima di fare qualsiasi cosa
     */
    @Override
    public void run(String... args) throws Exception {
        //Controllo idempotenza: se l'admin esiste già il seeder è stato eseguito
        //Questo evita di duplicare i dati ad ogni riavvio dell'applicazione
        if (userRepository.existsByEmail("admin@pokemarket.com")) {
            System.out.println("Database già popolato, seeder saltato");
            return;
        }
        System.out.println("Avvio seeder...");
        User admin = createAdmin(); //crea l'admin
        createInitialCatalog(admin); //crea i pokemon assegnati all'admin
        System.out.println("Seeder completato");
    }

    /*
    ADMIN: crea l'utente amministratore di sistema, funge da negozio ufficiale
    e possiede il catalogo iniziale di pokemon. Ha un wallet molto alto
    per poter gestire rimborsi e operazioni di sistema
     */
    private User createAdmin() {
        User admin = User.builder()
                .firstname("Admin")
                .lastname("System")
                .nickname("admin")
                .email("admin@pokemarket.com")
                .password(passwordEncoder.encode("admin123")) //BCrypt: la password viene hashata, mai salvata in chiaro
                .role(Role.ADMIN)
                .wallet(new BigDecimal("999999")) //wallet alto per operazioni di sistema
                .build();
        userRepository.save(admin);
        System.out.println("Admin creato");
        return admin;
    }

    /*
    CATALOGO INIZIALE: crea il catalogo iniziale di pokemon assegnati all'admin
    Un pokemon per ogni rarità, tutti con lo stato AVAILABLE (in vendita)
    Il prezzo è calcolato automaticamente in base alla rarità e all'eventuale shiny
    Nota: il prezzo è solo il valore di partenza, ogni utente può rivendere il pokemon al prezzo che preferisce
     */
    private void createInitialCatalog(User admin) {
        //lista di pokemon da inserire (1 per rarità)
        //PokemonSeed è un record helper definito in fondo alla classe
        List<PokemonSeed> seeds = List.of(
                new PokemonSeed("Absol", 359, 3, Rarity.BASIC, "Dark", null),
                new PokemonSeed("Ninetales Alola", 38, 7, Rarity.STAGE_1, "Ice", "Fairy"),
                new PokemonSeed("Samurott", 503, 5, Rarity.STAGE_2, "Water", null),
                new PokemonSeed("Shaymin Sky", 492, 4, Rarity.MYTHICAL, "Grass", "Flying"),
                new PokemonSeed("Suicune", 245, 2, Rarity.LEGENDARY, "Water", null),
                new PokemonSeed("Calyrex Ice", 898, 8, Rarity.UBER, "Psychic", "Ice")
        );

        for (PokemonSeed seed : seeds) {
            boolean shiny = isShiny(seed.rarity()); //determina casualmente se il pokemon è shiny
            BigDecimal price = pokemonService.calculatePrice(seed.rarity(), shiny); //calcola il prezzo base + eventuale bonus shiny
            Pokemon pokemon = Pokemon.builder()
                    .pokemonName(seed.name())
                    .pokedexNumber(seed.pokedexNumber())
                    .generation(seed.generation())
                    .rarity(seed.rarity())
                    .type1(seed.type1())
                    .type2(seed.type2())
                    .shiny(shiny)
                    .price(price)
                    .status(Status.AVAILABLE) //tutti i pokemon del catalogo iniziale sono in vendita
                    .owner(admin) //l'admin è il proprietario del catalogo iniziale
                    .build();

            pokemonRepository.save(pokemon);
            System.out.println(" " + seed.name() + (shiny ? "SHINY" : "") + " -> " + price + " crediti");
        }
    }
    /*
    LOGICA SHINY: determina casualmente se un pokemon è shiny
    Più è alta la rarità, più è bassa la probabilità di shiny
    una doppia rarità (pokemon raro + shiny) deve essere estremamente difficile
     */
    private boolean isShiny(Rarity rarity) {
        //threshold = denominatore della probabilità (es. 128 = 1/128)
        int threshold = switch (rarity) {
            case BASIC -> 128;
            case STAGE_1 -> 256;
            case STAGE_2 -> 512;
            case MYTHICAL -> 1024;
            case LEGENDARY -> 2048;
            case UBER -> 4096;
        };
        //genera un numero casuale tra 0 e threshold - 1
        //è shiny solo se esce esattamente 0 -> probabilità 1/threshold
        return random.nextInt(threshold) == 0;
    }

    /*
    RECORD HELPER: per definire i dati di un pokemon da inserire nel seeder.
    Un record è immutabile e genera automaticamente costruttore, getter, equals e toString
    usato solo internamente al seeder per evitare di ripetere il codice del builder
     */
    private record PokemonSeed(
            String name, //nome del pokemon
            int pokedexNumber, //numero del pokedex nazionale
            int generation, //generazione di introduzione
            Rarity rarity, //rarità che determina prezzo e probabilità shiny
            String type1, //tipo primario (obbligatorio)
            String type2 //tipo secondario (null se monotype)
    ) {}
}
