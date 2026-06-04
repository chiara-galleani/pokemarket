package com.pokemarket.controller;

import com.pokemarket.dto.UpdateUserRequest;
import com.pokemarket.entity.User;
import com.pokemarket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController //gestisce le richieste HTTP e serializza le risposte in JSON
//tutte le rotte di questo controller iniziano con "/api/v1/users"
@RequestMapping(value = "/api/v1/users")
@RequiredArgsConstructor //genera un costruttore per tutti i campi final
// Spring poi usa quel costruttore per inettare l'istanza di UserServic
public class UserController {

    private final UserService userService;

    // PATCH /api/v1/users/{userId} --> modifica profilo utente (user autenticato, admin)
    // uso PATCH e non PUT perché modifico solo certi campi di utente
    @PatchMapping(value = "/{userId}")
    public ResponseEntity<User> updateUser(
            //estrae il valore {userId} dall'URL
        @PathVariable Long userId,
        //de-serializza il JSON del body in un oggetto java
        @RequestBody UpdateUserRequest request
    ) {
        return ResponseEntity.ok(userService.updateUser(userId, request));
    }
}
