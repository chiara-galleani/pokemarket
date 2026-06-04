package com.pokemarket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    //chiave esterna idVenditore collegata a idUtente che vende
    @ManyToOne
    @JoinColumn(name = "seller_id") //possono essere null
    private User seller;

    //chiave esterna idCompratore collegata a idUtente che acquista
    @ManyToOne
    @JoinColumn(name = "buyer_id") //possono essere null
    private User buyer;

    //chiave esterna idPokemon collegata a idPokemon
    @ManyToOne
    @JoinColumn(name = "pokemon_id") //possono essere null
    private Pokemon pokemon;

    //data transazione
    @Column(nullable = false)
    private LocalDateTime transactionDate = LocalDateTime.now(); //devono avere una data

    //prezzo transazione
    @Column(nullable = false)
    private BigDecimal transactionPrice; //devono avere una transazione
}
