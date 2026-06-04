package com.pokemarket.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data //genera getter, setter, equals, hashCode e toString
@Builder //genera il pattern builder per creare gli oggetti
@NoArgsConstructor //genera il costruttore vuoto, JPA lo richiede obbligatoriamente
@AllArgsConstructor //genera il costruttore con tutti i campi, Builder lo richiede
@Entity
public class Pokemon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pokemonId; //Long è il tipo Java per numeri interi grandi

    @Column(nullable = false)
    private String pokemonName; //un pokemon deve sempre avere un nome

    @Column(nullable = false)
    private Integer pokedexNumber; //un pokemon deve sempre avere il numero di pokedex

    @Min(1)
    @Max(9)
    @Column(nullable = false)
    private Integer generation; //un pokemon deve sempre avere la generazione

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rarity rarity; //un pokemon deve sempre avere una rarità

    @Column(nullable = false)
    private String type1; //un pokemon deve sempre avere almeno un tipo

    private String type2;

    //la logica del prezzo base data la rarità viene messa nel PokemonService
    private BigDecimal price; //BigDecimal fa meglio gli arrotondamenti

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status; //un pokemon deve sempre avere uno stato

    private boolean shiny;

    @ManyToOne //molti pokemon possono appartenere allo stesso proprietario
    @JoinColumn(name = "owner_id", nullable = false) //ogni pokemon deve avere sempre un proprietario
    private User owner;
}
