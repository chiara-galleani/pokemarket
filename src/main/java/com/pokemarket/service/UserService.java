package com.pokemarket.service;

import com.pokemarket.dto.UpdateUserRequest;
import com.pokemarket.entity.Role;
import com.pokemarket.entity.User;
import com.pokemarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor //genera il costruttore per l'iniezione di UserRepository
public class UserService {

    private final UserRepository userRepository;

    public User updateUser(Long userId, UpdateUserRequest request) {
        //cerca l'utente nel database per id
        //findById restituisce lo userId oppure se non c'è lancia un'eccezione
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utente non trovato con id: " + userId));

        //recupera l'utente autenticato dal contesto di Spring Security
        //SecurityContextHolder --> contiene le informazioni di sicurezza della richiesta corrente
        //getContext() --> ottiene il contesto di sicurezza
        //getAuthentication() --> ottiene il token impostato dal JwtAuthenticationFilter
        //getPrincipal() --> restituisce l'oggetto utente (salvato come UserDetails nel filter)
        //(User) --> cast da UserDetails a User
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        //se l'utente non è un ADMIN e non ha lo stesso id dello user che vuole controllare lancia un'eccezione
        if (currentUser.getRole() != Role.ADMIN && !currentUser.getUserId().equals(userId)) {
            throw new RuntimeException("Non autorizzato");
        }

        //richiamo i setter dei campi che modifico
        //permetto anche che uno dei due campi non venga modificato
        if (request.getFirstname() != null) {
            user.setFirstname(request.getFirstname()); //ottengo il nome dalla richiesta
        }
        if (request.getLastname() != null) {
            user.setLastname(request.getLastname());
        }
        userRepository.save(user);
        return user;
    }
}
