package com.pokemarket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId; //da userId deriva l'owner in Pokemon

    @Column(nullable = false)
    private String firstname; //un utente deve avere sempre nome

    private String lastname; //un utente deve sempre avere cognome

    @Column(nullable = false, unique = true)
    private String nickname;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password; //un utente deve sempre avere una password

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; //un utente deve sempre avere un ruolo

    //portafoglio/saldo dell'utente
    @Column(nullable = false)
    private BigDecimal wallet = BigDecimal.ZERO; //default a 0.00

    //restituisce i ruoli dell'utente a Spring Security
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    //metodo per ottener la password
    @Override
    public String getPassword() {
        return password;
    }

    //metodo per ottenere lo username
    @Override
    public String getUsername() {
        return email;
    }

    //metodo che restituisce true se l'account non è scaduto
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    //metodo che restituisce true se l'account non è bloccato
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    //metodo che restituisce true se le credenziali non sono scadute
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    //metodo che restituisce true se l'account è abilitato e può fare login
    @Override
    public boolean isEnabled() {
        return true;
    }
}
