package com.pokemarket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
    private Long transactionId;
    private String nicknameSeller;
    private String nicknameBuyer;
    private String pokemonName;
    private Integer pokedexNumber;
    private LocalDateTime transactionDate;
    private BigDecimal transactionPrice;
}
