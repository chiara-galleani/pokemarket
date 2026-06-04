package com.pokemarket.repository;

import com.pokemarket.entity.Pokemon;
import com.pokemarket.entity.Transaction;
import com.pokemarket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySeller(User seller);
    List<Transaction> findByBuyer(User buyer);
    List<Transaction> findByPokemon(Pokemon pokemon);
}
