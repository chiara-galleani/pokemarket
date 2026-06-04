package com.pokemarket.dto;

import com.pokemarket.entity.Rarity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PokemonRequest {
    private String pokemonName;
    private Integer pokedexNumber;
    private Integer generation;
    private String type1;
    private String type2;
    private Rarity rarity;
    private BigDecimal price;
    private boolean shiny;
}
