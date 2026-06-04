package com.pokemarket.repository;

import com.pokemarket.entity.Pokemon;
import com.pokemarket.entity.User;
import com.pokemarket.entity.WishList;
import com.pokemarket.entity.WishlistId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<WishList, WishlistId> {
    Optional<WishList> findByUser(User user);
    void deleteByUser(User user);
    void deleteByPokemon (Pokemon pokemon);
}
