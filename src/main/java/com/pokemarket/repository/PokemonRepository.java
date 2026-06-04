package com.pokemarket.repository;

import com.pokemarket.entity.Status;
import com.pokemarket.entity.User;
import com.pokemarket.entity.Pokemon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PokemonRepository extends JpaRepository<Pokemon, Long> {
    List<Pokemon> findByOwner(User owner);
    List<Pokemon> findByStatus (Status status);
}
